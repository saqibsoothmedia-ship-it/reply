package com.smartautoreply.app.service

import android.app.PendingIntent
import android.content.Context
import android.util.Log
import com.smartautoreply.app.data.ModeController
import com.smartautoreply.app.data.ModeRepository
import com.smartautoreply.app.data.db.ContactListType
import com.smartautoreply.app.data.db.ContactRule
import com.smartautoreply.app.data.db.ContactRuleDao
import com.smartautoreply.app.data.db.ModeEntity
import com.smartautoreply.app.data.db.ReplyLogDao
import com.smartautoreply.app.data.db.ReplyLogEntry
import com.smartautoreply.app.data.db.ReplyOutcome
import com.smartautoreply.app.data.settings.ReplyScope
import com.smartautoreply.app.data.settings.SettingsRepository
import com.smartautoreply.app.domain.ScheduleMath
import com.smartautoreply.app.notifications.AppNotifier
import com.smartautoreply.app.notifications.modeTitle
import com.smartautoreply.app.ui.TimeFormat
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Decides whether to answer an incoming WhatsApp event and sends the reply. */
class ReplyEngine(
    private val context: Context,
    private val modeRepo: ModeRepository,
    private val settingsRepo: SettingsRepository,
    private val contactDao: ContactRuleDao,
    private val logDao: ReplyLogDao,
    private val controller: ModeController,
    private val notifier: AppNotifier,
) {
    private val mutex = Mutex()
    /** Call notifications are re-posted while ringing; remember which ones we've handled. */
    private val handledCalls = LinkedHashMap<String, Long>()

    /** Result of a successful auto-reply, used by the listener to tidy up WhatsApp's notification. */
    data class ReplyDone(
        val notificationKey: String,
        val conversationKey: String,
        val sender: String,
        val messageText: String,
        val contentIntent: PendingIntent?,
        val modeName: String,
        val hideEcho: Boolean,
    )

    /** Text we sent per chat, so WhatsApp's re-posted notification showing our own reply is never treated as a new message. */
    private val recentlySent = HashMap<String, Pair<String, Long>>()

    suspend fun handle(e: IncomingEvent): ReplyDone? = mutex.withLock {
        try {
            process(e)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to handle notification", t)
            null
        }
    }

    private suspend fun process(e: IncomingEvent): ReplyDone? {
        val now = System.currentTimeMillis()
        controller.enforceExpiry()
        val settings = settingsRepo.current()
        if (e.packageName == WhatsAppNotificationParser.WHATSAPP && !settings.enableWhatsApp) return null
        if (e.packageName == WhatsAppNotificationParser.WHATSAPP_BUSINESS && !settings.enableWhatsAppBusiness) return null

        // Our own reply echoed back by WhatsApp: ignore it completely.
        recentlySent[e.conversationKey]?.let { (sentText, at) ->
            if (now - at < 5 * 60_000L && e.messageText.isNotBlank() && e.messageText.trim() == sentText.trim()) return null
        }

        val mode = modeRepo.activeModes().firstOrNull() ?: return null
        val rules = contactDao.getAll()
        val isEmergency = rules.any { it.listType == ContactListType.EMERGENCY.name && matches(it, e) }

        if (e.kind != EventKind.MESSAGE) {
            handleCall(e, mode, isEmergency, settings.notifyEmergency, settings.notifyMissedCalls, settings.replyToMissedCalls, settings.cooldownMinutes, now)
            return null
        }

        // Ignore notification updates for messages that arrived before the mode was switched on.
        if (e.messageTimestamp in 1 until mode.activatedAt - 5_000) return null

        if (isEmergency) {
            if (shouldLog(e.conversationKey, ReplyOutcome.EMERGENCY_BYPASS, now)) {
                if (settings.notifyEmergency) notifier.emergency(e.sender, isCall = false)
                log(e, mode, ReplyOutcome.EMERGENCY_BYPASS)
            }
            return null
        }
        if (e.isGroup && !settings.replyToGroups) {
            logOnce(e, mode, ReplyOutcome.SKIPPED_GROUP, now); return null
        }
        if (rules.any { it.listType == ContactListType.EXCLUDED.name && matches(it, e) }) {
            logOnce(e, mode, ReplyOutcome.SKIPPED_EXCLUDED, now); return null
        }
        if (settings.replyScope == ReplyScope.SELECTED &&
            rules.none { it.listType == ContactListType.SELECTED.name && matches(it, e) }
        ) {
            logOnce(e, mode, ReplyOutcome.SKIPPED_NOT_SELECTED, now); return null
        }
        if (settings.workingHoursEnabled &&
            !ScheduleMath.isWithin(settings.workingStartMinute, settings.workingEndMinute, ScheduleMath.minuteOfDay(now))
        ) {
            logOnce(e, mode, ReplyOutcome.SKIPPED_HOURS, now); return null
        }

        if (inCooldown(e.conversationKey, mode, settings.cooldownMinutes, now)) return null

        val action = e.replyAction ?: return null
        val text = render(mode.message, e.sender, mode)
        val result = RemoteInputSender.send(context, action, text)
        logDao.prune(500)
        if (result.isFailure) {
            val err = result.exceptionOrNull()
            log(e, mode, ReplyOutcome.FAILED, err?.message ?: err?.javaClass?.simpleName ?: "")
            return null
        }
        recentlySent[e.conversationKey] = text to now
        if (recentlySent.size > 200) recentlySent.clear()
        log(e, mode, ReplyOutcome.REPLIED)
        val modeName = modeTitle(context, mode)
        if (settings.notifyEachReply && !settings.hideOwnReplies) notifier.replySent(e.sender, modeName)
        return ReplyDone(
            notificationKey = e.notificationKey,
            conversationKey = e.conversationKey,
            sender = if (e.isGroup && e.conversationTitle != null) "${e.sender} @ ${e.conversationTitle}" else e.sender,
            messageText = e.messageText,
            contentIntent = e.contentIntent,
            modeName = modeName,
            hideEcho = settings.hideOwnReplies,
        )
    }

    private suspend fun handleCall(
        e: IncomingEvent, mode: ModeEntity, isEmergency: Boolean,
        notifyEmergency: Boolean, notifyMissed: Boolean, replyMissed: Boolean, cooldown: Int, now: Long,
    ) {
        val key = "${e.kind}:${e.conversationKey}"
        val last = handledCalls[key]
        if (last != null && now - last < 2 * 60_000L) return
        handledCalls[key] = now
        if (handledCalls.size > 50) handledCalls.remove(handledCalls.keys.first())

        if (isEmergency) {
            if (notifyEmergency) notifier.emergency(e.sender, isCall = true)
            log(e, mode, ReplyOutcome.EMERGENCY_BYPASS, e.kind.name)
            return
        }
        if (e.kind == EventKind.INCOMING_CALL) {
            // Android gives third-party apps no way to answer, decline or message a WhatsApp call. We only record it.
            log(e, mode, ReplyOutcome.CALL_DETECTED, e.kind.name)
            return
        }
        // Missed call: some WhatsApp versions attach an inline-reply action; most do not.
        val action = e.replyAction
        var replied = false
        if (replyMissed && action != null && !inCooldown(e.conversationKey, mode, cooldown, now)) {
            replied = RemoteInputSender.send(context, action, render(mode.message, e.sender, mode)).isSuccess
        }
        log(e, mode, if (replied) ReplyOutcome.CALL_REPLIED else ReplyOutcome.CALL_DETECTED, e.kind.name)
        if (notifyMissed) notifier.missedCall(e.sender, replied)
    }

    /** Cooldown only counts replies sent since the current mode was switched on. */
    private suspend fun inCooldown(key: String, mode: ModeEntity, cooldownMinutes: Int, now: Long): Boolean {
        val last = logDao.lastReplyTime(key) ?: return false
        if (last < mode.activatedAt) return false
        return now - last < cooldownMinutes * 60_000L
    }

    private val lastSkipLog = HashMap<String, Long>()

    /** Skips are logged at most once per chat every 30 minutes to keep the log readable. */
    private fun shouldLog(key: String, outcome: ReplyOutcome, now: Long): Boolean {
        val k = "$outcome:$key"
        val last = lastSkipLog[k]
        if (last != null && now - last < 30 * 60_000L) return false
        lastSkipLog[k] = now
        if (lastSkipLog.size > 200) lastSkipLog.clear()
        return true
    }

    private suspend fun logOnce(e: IncomingEvent, mode: ModeEntity, outcome: ReplyOutcome, now: Long) {
        if (shouldLog(e.conversationKey, outcome, now)) log(e, mode, outcome)
    }

    private suspend fun log(e: IncomingEvent, mode: ModeEntity?, outcome: ReplyOutcome, detail: String = "") {
        logDao.insert(
            ReplyLogEntry(
                timestamp = System.currentTimeMillis(),
                packageName = e.packageName,
                conversationKey = e.conversationKey,
                sender = if (e.isGroup && e.conversationTitle != null) "${e.sender} @ ${e.conversationTitle}" else e.sender,
                isGroup = e.isGroup,
                modeType = mode?.type,
                outcome = outcome.name,
                detail = detail,
            )
        )
    }

    private fun render(template: String, sender: String, mode: ModeEntity): String {
        val firstName = sender.split(' ').firstOrNull { it.isNotBlank() } ?: sender
        val until = if (mode.autoOffAt > 0) TimeFormat.time(context, mode.autoOffAt) else ""
        return template.replace("{name}", firstName).replace("{until}", until).trim()
    }

    companion object {
        private const val TAG = "ReplyEngine"

        private fun norm(s: String) = WhatsAppNotificationParser.clean(s).lowercase().replace(Regex("\\s+"), " ")

        /** Matches a contact rule by name (as shown in WhatsApp) or, when available, by phone number. */
        fun matches(rule: ContactRule, e: IncomingEvent): Boolean {
            val names = listOfNotNull(e.sender, e.conversationTitle).map { norm(it) }
            if (rule.name.isNotBlank() && norm(rule.name) in names) return true
            val rp = WhatsAppNotificationParser.digits(rule.phone)
            if (rp.length < 7) return false
            val candidates = listOfNotNull(e.phoneDigits, WhatsAppNotificationParser.digits(e.sender))
                .filter { it.length >= 7 }
            return candidates.any { it.takeLast(10) == rp.takeLast(10) }
        }
    }
}
