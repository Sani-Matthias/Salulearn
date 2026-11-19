package com.example.data.catalog

import com.example.model.Achievement
import com.example.model.BlogArticle
import com.example.model.CategoryId
import com.example.model.CategoryInfo
import com.example.model.ShopItem
import com.example.model.ShopItemType

object AppCatalog {
    val categories: List<CategoryInfo> = listOf(
        CategoryInfo(
            id = CategoryId.LERNPFAD,
            label = "Lernpfad",
            description = "Kurse & Lektionen",
            icon = "🗺️",
            colorHex = 0xFF1CB0F6,
            colorDarkHex = 0xFF0090D4,
            tintHex = 0xFFE5F7FE
        ),
        CategoryInfo(
            id = CategoryId.NOTFALL,
            label = "Notfall",
            description = "Schnelle Sofort-Hilfe",
            icon = "⚠️",
            colorHex = 0xFFFF4B4B,
            colorDarkHex = 0xFFCC3333,
            tintHex = 0xFFFFE5E5
        ),
        CategoryInfo(
            id = CategoryId.SZENARIOS,
            label = "Szenarios",
            description = "Übungen zum Durchspielen",
            icon = "👥",
            colorHex = 0xFF58CC02,
            colorDarkHex = 0xFF46A302,
            tintHex = 0xFFEAFFC4
        ),
        CategoryInfo(
            id = CategoryId.SPEZIELLES,
            label = "Spezielles",
            description = "Extra-Themen",
            icon = "💎",
            colorHex = 0xFFFFD700,
            colorDarkHex = 0xFFCCA300,
            tintHex = 0xFFFFF6D6
        )
    )

    fun getCategory(id: CategoryId): CategoryInfo =
        categories.find { it.id == id } ?: categories.first()

    val shopItems: List<ShopItem> = listOf(
        ShopItem(
            id = "frame_bronze",
            type = ShopItemType.FRAME,
            name = "Bronze-Rahmen",
            description = "Ein schlichter Bronze-Ring um dein Profilbild.",
            price = 200,
            preview = "🥉"
        ),
        ShopItem(
            id = "frame_gold",
            type = ShopItemType.FRAME,
            name = "Gold-Rahmen",
            description = "Glänzender Gold-Ring für dein Profilbild.",
            price = 500,
            preview = "🥇"
        ),
        ShopItem(
            id = "frame_neon",
            type = ShopItemType.FRAME,
            name = "Neon-Rahmen",
            description = "Leuchtender Neon-Ring, der ins Auge sticht.",
            price = 800,
            preview = "💠"
        ),
        ShopItem(
            id = "frame_flame",
            type = ShopItemType.FRAME,
            name = "Flammen-Rahmen",
            description = "Animierter Feuer-Ring für echte Streak-Helden.",
            price = 1200,
            preview = "🔥"
        ),
        ShopItem(
            id = "frame_pro",
            type = ShopItemType.FRAME,
            name = "Pro-Rahmen",
            description = "Exklusiver animierter Rahmen nur für Pro-Mitglieder.",
            price = 0,
            proOnly = true,
            preview = "⭐"
        ),
        ShopItem(
            id = "theme_forest",
            type = ShopItemType.THEME,
            name = "Wald",
            description = "Sattes Grün als neue Akzentfarbe der App.",
            price = 400,
            preview = "🌲"
        ),
        ShopItem(
            id = "theme_ocean",
            type = ShopItemType.THEME,
            name = "Ozean",
            description = "Kühles Blau als neue Akzentfarbe der App.",
            price = 600,
            preview = "🌊"
        ),
        ShopItem(
            id = "theme_sunset",
            type = ShopItemType.THEME,
            name = "Sonnenuntergang",
            description = "Warmes Orange-Pink als neue Akzentfarbe der App.",
            price = 600,
            preview = "🌅"
        )
    )

    val achievements: List<Achievement> = listOf(
        Achievement("first_login", "Willkommen!", "Erstelle dein Konto", "🎉"),
        Achievement("streak_3", "Auf dem Weg", "3 Tage Streak", "🔥"),
        Achievement("streak_7", "Eine Woche!", "7 Tage Streak", "⭐"),
        Achievement("streak_30", "Unaufhaltsam", "30 Tage Streak", "🏆"),
        Achievement("xp_100", "Lernender", "100 XP gesammelt", "📚"),
        Achievement("xp_500", "Fleissig", "500 XP gesammelt", "💪"),
        Achievement("xp_1000", "Experte", "1000 XP gesammelt", "🎓"),
        Achievement("first_mission", "Erster Schritt", "Erste Mission abgeschlossen", "✅"),
        Achievement("half_complete", "Halbzeit!", "50% des Kurses abgeschlossen", "🌟"),
        Achievement("full_hearts", "Perfektionist", "Alle 5 Herzen behalten", "❤️")
    )

    data class SourceOption(val value: String, val label: String, val emoji: String)

    val signupSources: List<SourceOption> = listOf(
        SourceOption("tiktok", "TikTok", "🎵"),
        SourceOption("instagram", "Instagram", "📸"),
        SourceOption("facebook", "Facebook", "👍"),
        SourceOption("friends", "Freunde/Familie", "🧑‍🤝‍🧑"),
        SourceOption("google", "Google", "🔍"),
        SourceOption("other", "Sonstiges", "✨")
    )

    val blogArticles: List<BlogArticle> = listOf(
        BlogArticle(
            id = "notruf-144",
            tag = "Grundlagen",
            tagColorHex = 0xFFFF4B4B,
            date = "Erste-Hilfe Guide",
            readTime = "3 Min. Lesezeit",
            title = "Notruf 144 vs. 112 in Österreich: Was du wissen musst",
            summary = "Warum 144 bei medizinischen Notfällen in Österreich die schnellste Verbindung zur Rettung ist und wie die 5 W-Fragen funktionieren.",
            body = "In Österreich erreichst du über 144 direkt die Rettungsleitstelle. Der europäische Notruf 112 funktioniert ebenfalls kostenlos in ganz Europa, landet in Österreich aber zuerst bei der Polizei, die den Einsatz anschließend weiterleitet.\n\nMerke dir beim Absetzen des Notrufs die 5 W-Fragen: Wer ruft an? Wo ist der Notfall? Was ist passiert? Wie viele Verletzte gibt es? Und: Immer auf Rückfragen der Leitstelle warten – niemals zuerst auflegen!"
        ),
        BlogArticle(
            id = "erc-2025-cpr",
            tag = "Reanimation",
            tagColorHex = 0xFFE8325A,
            date = "ERC 2025 Leitlinien",
            readTime = "4 Min. Lesezeit",
            title = "Herzdruckmassage nach ERC 2025: 100–120x pro Minute",
            summary = "Mit der richtigen Handposition in der Brustkorbmitte und 5–6 cm Drucktiefe hältst du den Kreislauf aufrecht, bis der Rettungsdienst übernimmt.",
            body = "Bei einem Herzstillstand zählt jede Sekunde. Nach den aktuellen Empfehlungen drückst du kräftig 5 bis 6 cm tief in die Mitte des Brustkorbs – 100 bis 120 Mal pro Minute.\n\nDer klassische Rhythmus beträgt 30 Kompressionen zu 2 Beatmungen. Wenn du keine Beatmungsausbildung hast oder dich unwohl fühlst, führe die Herzdruckmassage kontinuierlich ohne Unterbrechung durch – auch das rettet Leben!"
        ),
        BlogArticle(
            id = "stabile-seitenlage",
            tag = "Praxis",
            tagColorHex = 0xFF58CC02,
            date = "Schritt-für-Schritt",
            readTime = "3 Min. Lesezeit",
            title = "Bewusstlos mit normaler Atmung? So geht die stabile Seitenlage",
            summary = "Warum die Kontrolle der Atmung maximal 10 Sekunden dauert und wie die Seitenlage die Atemwege zuverlässig freihält.",
            body = "Wenn eine Person nicht auf Ansprache und sanftes Rütteln an den Schultern reagiert, prüfe nach dem Überstrecken des Kopfes maximal 10 Sekunden lang durch Sehen, Hören und Fühlen die Atmung.\n\nAtmet die Person normal, drehe sie in die stabile Seitenlage und überstrecke den Kopf leicht nach hinten, sodass der Mund der tiefste Punkt ist. So können Speichel oder Erbrochenes abfließen und die Zunge blockiert nicht die Atemwege."
        ),
        BlogArticle(
            id = "fast-test",
            tag = "Notfallwissen",
            tagColorHex = 0xFF1CB0F6,
            date = "Prävention",
            readTime = "2 Min. Lesezeit",
            title = "Schlaganfall erkennen mit dem FAST-Test",
            summary = "Face, Arms, Speech, Time – schon ein einziger positiver Test bedeutet: Sofort 144 anrufen.",
            body = "Beim Schlaganfall sterben pro Minute Millionen Nervenzellen ab. Mit dem FAST-Test erkennst du Warnzeichen in Sekunden:\n\n• Face: Bitte die Person zu lächeln – hängt ein Mundwinkel?\n• Arms: Beide Arme nach vorne strecken – sinkt ein Arm ab?\n• Speech: Einen einfachen Satz nachsprechen – klingt die Sprache verwaschen?\n• Time: Keine Sekunde warten, sofort 144 wählen!"
        )
    )
}
