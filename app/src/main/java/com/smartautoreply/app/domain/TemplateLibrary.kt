package com.smartautoreply.app.domain

import androidx.annotation.StringRes
import com.smartautoreply.app.R

enum class TemplateCategory(@StringRes val labelRes: Int) {
    PROFESSIONAL(R.string.tpl_professional),
    ISLAMIC(R.string.tpl_islamic),
    FRIENDLY(R.string.tpl_friendly),
    BUSINESS(R.string.tpl_business),
    MINIMAL(R.string.tpl_minimal),
}

data class StyledTemplate(val category: TemplateCategory, val text: String)

/**
 * Ready-made styled messages. They use WhatsApp formatting (*bold*, _italic_) and emoji,
 * since WhatsApp does not support coloured text. {name} becomes the sender's first name.
 */
object TemplateLibrary {

    private const val LINE = "━━━━━━━━━━━━"

    fun forMode(type: ModeType): List<StyledTemplate> = when (type) {
        ModeType.NAMAZ -> listOf(
            StyledTemplate(TemplateCategory.ISLAMIC, "🕌 *Assalamualaikum wa Rahmatullah*\n$LINE\nMain is waqt *Namaz* ada kar raha hoon.\nNamaz ke baad InshaAllah aapko reply karunga. 🤲\n$LINE\n_JazakAllah Khair_ 🌙"),
            StyledTemplate(TemplateCategory.ISLAMIC, "🕌 *السلام علیکم ورحمۃ اللہ*\n\nمیں اس وقت نماز ادا کر رہا ہوں۔\nنماز کے بعد ان شاء اللہ آپ کو جواب دوں گا۔ 🤲\n\n_جزاک اللہ خیر_"),
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Assalamu Alaikum {name},*\n\nI am currently offering _Namaz_ 🕌 and will respond to your message shortly after.\n\n_JazakAllah Khair for your patience._"),
            StyledTemplate(TemplateCategory.FRIENDLY, "Assalamualaikum {name}! 🌙\nAbhi Namaz parh raha hoon 🕌 thori der mein reply karta hoon InshaAllah 😊"),
            StyledTemplate(TemplateCategory.MINIMAL, "🕌 Namaz time — reply shortly, InshaAllah."),
        )
        ModeType.BUSY -> listOf(
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Hello {name},*\n\nThank you for your message. I'm currently in a meeting or working on a priority task and can't respond right now.\n\nI'll get back to you as soon as possible. 💼\n\n_Best regards_"),
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Assalamualaikum {name},*\n\nAapka message mil gaya hai. ✅\nMain is waqt ek zaroori kaam / meeting mein masroof hoon.\n\nFarigh hote hi aapko jawab dunga.\n_Shukriya_ 🙏"),
            StyledTemplate(TemplateCategory.BUSINESS, "🟢 *Thank you for contacting us!*\n$LINE\nWe've received your message and will reply shortly.\n\n🕘 *Hours:* Mon–Sat, 9 AM – 6 PM\n📞 For urgent matters, please call.\n$LINE\n_We appreciate your patience._"),
            StyledTemplate(TemplateCategory.FRIENDLY, "Hey {name}! 👋\nAbhi kaam mein thora busy hoon 💼 free hote hi reply karta hoon. Shukriya! 😊"),
            StyledTemplate(TemplateCategory.MINIMAL, "💼 Busy right now — will reply soon."),
        )
        ModeType.SLEEP -> listOf(
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Hi {name},*\n\nI'm currently away and resting. 🌙\nYour message has been received and I'll respond as soon as I'm back.\n\n_Thank you for understanding._"),
            StyledTemplate(TemplateCategory.PROFESSIONAL, "🌙 *Abhi so raha hoon*\n$LINE\nAapka message mil gaya hai, uthne ke baad reply karunga.\n\n🔴 *Emergency ho to call karein.*\n$LINE"),
            StyledTemplate(TemplateCategory.ISLAMIC, "🌙 *Assalamualaikum {name}*\n\nMain abhi aaram kar raha hoon. Fajr ke baad InshaAllah reply karunga. 🤲\n\n_Allah Hafiz_"),
            StyledTemplate(TemplateCategory.FRIENDLY, "😴 Zzz... {name}, main abhi so raha hoon!\nSubah uth kar reply karunga InshaAllah ☀️\n_Good night_ 🌙"),
            StyledTemplate(TemplateCategory.MINIMAL, "🌙 Sleeping — will reply in the morning."),
        )
        ModeType.DRIVING -> listOf(
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Hi {name},*\n\n🚗 I'm driving right now and can't reply safely.\nI'll get back to you once I've reached my destination.\n\n_Thank you!_"),
            StyledTemplate(TemplateCategory.PROFESSIONAL, "🚗 *Driving Mode ON*\n$LINE\nMain abhi gaari chala raha hoon.\nSafety ki wajah se reply nahi kar sakta. 🛑\nPohanch kar rabta karunga.\n$LINE"),
            StyledTemplate(TemplateCategory.ISLAMIC, "🚗 *Assalamualaikum {name}*\n\nAbhi safar mein hoon aur drive kar raha hoon. Pohanch kar InshaAllah reply karunga. 🤲"),
            StyledTemplate(TemplateCategory.FRIENDLY, "Hey {name}! 🚗💨 Abhi drive kar raha hoon, pohanch kar baat karta hoon 👍"),
            StyledTemplate(TemplateCategory.MINIMAL, "🚗 Driving — will reply when I arrive."),
        )
        ModeType.DND -> listOf(
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Hello {name},*\n\nI'm currently unavailable and not checking messages. 🔕\nI'll respond as soon as I'm available.\n\n_Thank you for your patience._"),
            StyledTemplate(TemplateCategory.PROFESSIONAL, "🔕 *Filhal available nahi hoon*\n\nAapka message mil gaya hai. ✅\nJald hi rabta karunga.\n\n🔴 _Zaroori kaam ho to call karein._"),
            StyledTemplate(TemplateCategory.BUSINESS, "📌 *Auto-reply*\n$LINE\nThank you for your message! Our team is currently unavailable.\nWe'll respond on the next working day.\n$LINE\n_Thank you for choosing us_ 🟢"),
            StyledTemplate(TemplateCategory.FRIENDLY, "{name}, abhi thora break par hoon 🔕☕ baad mein baat karte hain! 😊"),
            StyledTemplate(TemplateCategory.MINIMAL, "🔕 Not available right now."),
        )
        ModeType.CUSTOM -> listOf(
            StyledTemplate(TemplateCategory.PROFESSIONAL, "*Hello {name},*\n\n✈️ I'm currently travelling with limited access to my phone.\nI'll reply as soon as I can.\n\n_Thank you!_"),
            StyledTemplate(TemplateCategory.BUSINESS, "📌 *Out of Office*\n$LINE\nI'm away right now and will reply when I'm back.\n\n📞 For urgent matters, please call.\n$LINE\n_Thank you!_"),
            StyledTemplate(TemplateCategory.ISLAMIC, "✈️ *Assalamualaikum {name}*\n\nMain abhi safar mein hoon. InshaAllah pohanch kar jawab dunga. 🤲\n\n_Dua mein yaad rakhiye_ 🌙"),
            StyledTemplate(TemplateCategory.FRIENDLY, "✈️ Hello {name}! Main abhi safar mein hoon 🧳 Pohanch kar reply karunga InshaAllah 😊"),
            StyledTemplate(TemplateCategory.MINIMAL, "✈️ Travelling — will reply soon."),
        )
    }

    /** Coloured emoji the user can drop into a message. */
    val colorEmoji = listOf(
        "🟢", "🔵", "🟣", "🟠", "🔴", "🟡", "⚫", "⚪",
        "💚", "💙", "💜", "🧡", "❤️", "💛", "🤍",
        "✨", "⭐", "🌙", "☀️", "✅", "📌", "📞", "🕘",
        "🕌", "🤲", "🙏", "💼", "🚗", "😴", "🔕", "✈️", "😊", "👋", "👍",
    )

    /** Divider lines for a framed, "designed" look. */
    val dividers = listOf(
        "━━━━━━━━━━━━",
        "┈┈┈┈┈┈┈┈┈┈┈┈",
        "✦ ✦ ✦",
        "• • • • •",
        "🌙 ── ✦ ── 🌙",
        "🟢🟢🟢🟢🟢",
        "〰〰〰〰〰",
    )
}
