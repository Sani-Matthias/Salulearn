package com.example.data.catalog

import com.example.model.Lesson
import com.example.model.LessonStep
import com.example.model.Module
import com.example.model.TextSlideStyle

internal object LessonsPart1 {
    val module1 = Module(
        id = "mod1",
        title = "Notfall-Grundlagen",
        description = "Erste Schritte im Notfall",
        colorHex = 0xFFFF4B4B,
        colorDarkHex = 0xFFCC3333,
        emoji = "🚨",
        lessons = listOf(
            Lesson(
                id = "l1",
                title = "Der Notruf",
                subtitle = "144 – Die Lebensretter-Nummer",
                emoji = "📞",
                colorHex = 0xFFFF4B4B,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro(
                        emoji = "📞",
                        title = "Der Notruf",
                        subtitle = "Lerne, wie du im Notfall richtig Hilfe rufst und Leben rettest"
                    ),
                    LessonStep.TextSlide(
                        emoji = "⛓️",
                        title = "Die österreichische Rettungskette",
                        content = "1. Erkennen – Notfall feststellen\n2. Notruf absetzen (144 / 112)\n3. Erste Hilfe leisten\n4. Rettungsdienst übernimmt\n\nJedes Glied der Kette ist entscheidend – du als Ersthelfer bist das erste und wichtigste Glied!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.TextSlide(
                        emoji = "🇦🇹",
                        title = "Die Notrufnummern in Österreich",
                        content = "144 – Rettung\n122 – Feuerwehr\n133 – Polizei\n112 – Europäischer Notruf (gilt EU-weit)\n\nAlle Nummern sind kostenlos, 24 Stunden am Tag erreichbar. In Österreich ist 144 die wichtigste Nummer für medizinische Notfälle!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Welche Notrufnummer rufst du in Österreich bei einem medizinischen Notfall?",
                        options = listOf("133", "122", "144", "911"),
                        correctIndex = 2,
                        explanation = "144 ist die österreichische Notrufnummer für die Rettung. Der Euronotruf 112 funktioniert in Österreich auch – er landet aber bei der Polizei, welche dann die Rettung alarmiert. Bei medizinischen Notfällen wählst du daher am besten direkt 144."
                    ),
                    LessonStep.TextSlide(
                        emoji = "❓",
                        title = "Die 5 W-Fragen",
                        content = "✅ WER ruft an?\n✅ WO ist der Notfall?\n✅ WAS ist passiert?\n✅ WIE VIELE Personen sind betroffen?\n✅ WARTEN auf Rückfragen!\n\nMerke dir: Lege nie zuerst auf!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist KEIN \"W\" der 5 W-Fragen beim Notruf?",
                        options = listOf("Wer ruft an?", "Wo ist der Notfall?", "Warum ist er allein?", "Wie viele Verletzte?"),
                        correctIndex = 2,
                        explanation = "\"Warum\" gehört nicht zu den 5 Ws. Die 5 Ws sind: Wer, Wo, Was, Wie viele, Warten."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Beim Notruf sollst du immer warten, bis die Leitstelle das Gespräch beendet.",
                        correct = true,
                        explanation = "Richtig! Die Leitstelle kann dir noch wichtige Anweisungen geben – lege nie zuerst auf!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was gibst du beim Notruf als erstes an?",
                        options = listOf("Deine Telefonnummer", "Den genauen Unfallort", "Dein Alter", "Die Uhrzeit"),
                        correctIndex = 1,
                        explanation = "Der Unfallort ist das Wichtigste – damit können Sanitäter sofort starten. Ohne Ort keine Hilfe!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Welche Notrufnummer ist in Österreich für die Feuerwehr zuständig?",
                        options = listOf("144", "133", "122", "112"),
                        correctIndex = 2,
                        explanation = "122 ist die Feuerwehr-Nummer in Österreich. 144 = Rettung, 133 = Polizei, 112 = Europäischer Notruf."
                    ),
                    LessonStep.Complete(xpEarned = 20)
                )
            ),
            Lesson(
                id = "l2",
                title = "Unfallstelle sichern",
                subtitle = "Eigenschutz & Absicherung",
                emoji = "⚠️",
                colorHex = 0xFFFF9600,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro(
                        emoji = "⚠️",
                        title = "Unfallstelle sichern",
                        subtitle = "Deine Sicherheit kommt zuerst – nur so kannst du wirklich helfen"
                    ),
                    LessonStep.TextSlide(
                        emoji = "🦺",
                        title = "Eigenschutz geht vor!",
                        content = "Bevor du hilfst, muss die Unfallstelle sicher sein.\n\nBei einem Autounfall in Österreich gilt: \n1. Rettungsgasse bilden! Ohne diese, kommt die Hilfe nicht dort an, wo diese gebraucht wird. \n2. Stelle dein Auto sicher an der Unfallstelle ab. \n3. Warnblinkanlage einschalten.\n4. Vor dem Aussteigen Warnweste anlegen.\n5. Warndreieck aufstellen.\n6. Hilfe leisten",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist das Erste, was du bei einem Verkehrsunfall tust?",
                        options = listOf("Sofort zum Verletzten rennen", "Fotos machen", "Sich selbst sichern und Unfallstelle absichern", "Auf die Polizei warten"),
                        correctIndex = 2,
                        explanation = "Eigenschutz ist das Wichtigste! Nur wer selbst sicher ist, kann anderen helfen."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie weit vor dem Unfallort stellst du auf der Autobahn das Warndreieck auf?",
                        options = listOf("15 Meter", "25 Meter", "50 Meter", "100 Meter"),
                        correctIndex = 3,
                        explanation = "Auf der Autobahn mindestens 100 m Abstand. Auf Freilandstraßen 50–100 m, innerorts mindestens 50 m."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Eine Warnweste musst du nur nachts tragen.",
                        correct = false,
                        explanation = "Falsch! Die Warnweste ist bei JEDEM Unfall zu tragen – egal ob Tag oder Nacht!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Warum parkst du dein Auto zwischen der Unfallstelle und dem Warndreieck?",
                        options = listOf(
                            "Es sieht ordentlicher aus",
                            "Damit du besser sehen kannst",
                            "Um das eigene Fahrzeug zu sichern, und einen Pufferschutz für die Verletzten zu schaffen",
                            "Das ist egal"
                        ),
                        correctIndex = 2,
                        explanation = "Dein Fahrzeug bildet einen Schutzpuffer zwischen fließendem Verkehr und der Unfallstelle."
                    ),
                    LessonStep.Complete(xpEarned = 20)
                )
            ),
            Lesson(
                id = "l3",
                title = "Bewusstsein prüfen",
                subtitle = "Ist die Person ansprechbar?",
                emoji = "🤔",
                colorHex = 0xFFCE82FF,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro(
                        emoji = "🤔",
                        title = "Bewusstsein prüfen",
                        subtitle = "So erkennst du, ob jemand ansprechbar ist und was als nächstes zu tun ist"
                    ),
                    LessonStep.TextSlide(
                        emoji = "👋",
                        title = "Ansprechen & Berühren",
                        content = "Geh sicher zur Person und prüfe:\n\n1. Laut ansprechen: „Hallo! Können Sie mich hören?\"\n2. Schultern schütteln\n3. Keine Reaktion → Person ist bewusstlos → Notruf 144!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie prüfst du, ob jemand noch bei Bewusstsein ist?",
                        options = listOf("Ins Ohr schreien und Arme schütteln", "Laut ansprechen und Schultern sanft schütteln", "Kaltes Wasser ins Gesicht", "Puls messen"),
                        correctIndex = 1,
                        explanation = "Laut ansprechen + Schultern schütteln ist korrekt. Kein heftiges Schütteln – das kann Verletzungen verschlimmern!"
                    ),
                    LessonStep.TextSlide(
                        emoji = "🔤",
                        title = "Der Notfallcheck (Österreich)",
                        content = "In Österreich lernst du beim Roten Kreuz den Notfallcheck:\n\n1. Bewusstsein prüfen – laut ansprechen & sanft an den Schultern rütteln\n2. Hilferuf – laut um Hilfe rufen, jemanden zum Notruf 144 schicken\n3. Atemwege freimachen – Kopf vorsichtig überstrecken, Kinn anheben\n4. Atemkontrolle – max. 10 Sek.: sehen, hören, fühlen – atmet die Person normal?\n\nDas Ergebnis entscheidet, was als Nächstes zu tun ist (stabile Seitenlage oder Wiederbelebung).",
                        style = TextSlideStyle.DEFAULT
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist beim Notfallcheck der dritte Schritt?",
                        options = listOf(
                            "Den Puls am Handgelenk messen",
                            "Atemwege freimachen (Kopf überstrecken, Kinn anheben)",
                            "Sofort mit der Herzdruckmassage beginnen",
                            "Die Person zudecken"
                        ),
                        correctIndex = 1,
                        explanation = "Nach Bewusstsein prüfen und Hilferuf machst du die Atemwege frei: Kopf überstrecken, Kinn anheben – sonst kann die zurückgesunkene Zunge die Atmung blockieren."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Wenn jemand auf Ansprechen nicht reagiert, ist das sofort ein Notfall.",
                        correct = true,
                        explanation = "Richtig! Keine Reaktion = Bewusstlosigkeit = Notruf 144 sofort absetzen!"
                    ),
                    LessonStep.Ordering(
                        question = "Bringe den Notfallcheck in die richtige Reihenfolge:",
                        items = listOf(
                            "Atemwege freimachen (Kopf überstrecken)",
                            "Bewusstsein prüfen (ansprechen, rütteln)",
                            "Atemkontrolle (sehen, hören, fühlen)",
                            "Hilferuf (laut um Hilfe rufen)"
                        ),
                        correctOrder = listOf(1, 3, 0, 2),
                        explanation = "Notfallcheck: Bewusstsein prüfen → Hilferuf → Atemwege freimachen → Atemkontrolle. Diese Reihenfolge ist entscheidend!"
                    ),
                    LessonStep.Complete(xpEarned = 20)
                )
            )
        )
    )

    val module2 = Module(
        id = "mod2",
        title = "Herzstillstand & CPR",
        description = "Reanimation kann Leben retten",
        colorHex = 0xFFFF6B35,
        colorDarkHex = 0xFFCC4411,
        emoji = "❤️",
        lessons = listOf(
            Lesson(
                id = "l4",
                title = "Herzstillstand erkennen",
                subtitle = "Schnell handeln, Leben retten",
                emoji = "💔",
                colorHex = 0xFFFF6B35,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("💔", "Herzstillstand erkennen", "Jede Minute zählt – lerne die Zeichen eines Herzstillstands zu erkennen"),
                    LessonStep.TextSlide(
                        emoji = "🚨",
                        title = "Was ist ein Herzstillstand?",
                        content = "Ein Herzstillstand tritt auf, wenn das Herz aufhört zu pumpen. Das Gehirn bekommt keinen Sauerstoff mehr.\n\nNach nur 4-6 Minuten beginnen irreversible Hirnschäden!\n\nDeshalb: Sofort handeln!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Welches Zeichen deutet NICHT auf einen Herzstillstand hin?",
                        options = listOf("Person ist bewusstlos", "Keine normale Atmung", "Person führt ein Gespräch", "Keine Reaktion auf Ansprache"),
                        correctIndex = 2,
                        explanation = "Wenn jemand ein Gespräch führt, ist kein Herzstillstand vorhanden. Zeichen: Bewusstlosigkeit, keine Atmung, keine Reaktion."
                    ),
                    LessonStep.TextSlide(
                        emoji = "⚠️",
                        title = "Achtung: Schnappatmung!",
                        content = "Schnappatmung = unregelmäßige, keuchende oder röchelnde Atemzüge.\n\nDas ist KEINE normale Atmung!\n\nWenn du Schnappatmung siehst → Herzstillstand → Sofort CPR beginnen!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.TrueFalse(
                        statement = "Schnappatmung ist eine normale Form der Atmung und kein Notfallzeichen.",
                        correct = false,
                        explanation = "Falsch! Schnappatmung ist ein Zeichen des Herzstillstands. Sofort mit CPR beginnen und 144 anrufen!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was machst du als Erstes bei einer bewusstlosen Person ohne Atmung?",
                        options = listOf("Ruhig abwarten und beobachten", "144 anrufen und sofort CPR beginnen", "Essen und Trinken geben", "Auf die Seite drehen"),
                        correctIndex = 1,
                        explanation = "144 anrufen (oder jemanden schicken) und sofort CPR starten. Jede Sekunde zählt!"
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l5",
                title = "Herzdruckmassage",
                subtitle = "Du kannst ein Leben retten",
                emoji = "🫀",
                colorHex = 0xFFE8325A,
                xpReward = 30,
                estimatedMin = 4,
                steps = listOf(
                    LessonStep.Intro("🫀", "Herzdruckmassage", "Die wichtigste Erste-Hilfe-Maßnahme – einfacher als du denkst!"),
                    LessonStep.TextSlide(
                        emoji = "✋",
                        title = "Handposition & Technik",
                        content = "So geht die Herzdruckmassage:\n\n1. Person auf harten Untergrund legen\n2. Handballen auf die MITTE des Brustkorbs\n3. Zweite Hand darüber legen, Finger verschränken\n4. Arme GESTRECKT halten\n5. 5-6 cm tief drücken\n6. Vollständig entlasten zwischen Drücken",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie tief muss die Herzdruckmassage mindestens sein?",
                        options = listOf("2-3 cm", "3-4 cm", "5-6 cm", "8-10 cm"),
                        correctIndex = 2,
                        explanation = "Mindestens 5 cm, maximal 6 cm bei Erwachsenen. Zu flach = unwirksam, zu tief = Verletzungsgefahr."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie schnell soll die Herzdruckmassage durchgeführt werden?",
                        options = listOf("60-80 pro Minute", "80-100 pro Minute", "100-120 pro Minute", "140-160 pro Minute"),
                        correctIndex = 2,
                        explanation = "100-120 Kompressionen pro Minute – entspricht dem Rhythmus von \"Stayin' Alive\" von den Bee Gees!"
                    ),
                    LessonStep.TextSlide(
                        emoji = "🔢",
                        title = "Der 30:2 Rhythmus (ERC 2025)",
                        content = "30 Kompressionen → 2 Beatmungen → 30 Kompressionen → ...\n\nFür Laien ohne Beatmungs-Training:\nNur Kompressionen kontinuierlich – das ist laut ERC 2025 auch bei Erwachsenen wirksam!\n\nWichtig: Nicht unterbrechen – max. 10 Sekunden Pause.\n\nBei Kindern (1 Jahr bis Pubertät): Laien führen ebenfalls 30:2 durch. Wer in Kinder-Wiederbelebung geschult ist, beginnt mit 5 Beatmungen und nutzt dann 15:2.",
                        style = TextSlideStyle.DEFAULT
                    ),
                    LessonStep.TrueFalse(
                        statement = "Bei der Herzdruckmassage soll man die Arme gebeugt halten.",
                        correct = false,
                        explanation = "Falsch! Arme immer gestreckt halten. So überträgst du dein Körpergewicht effizient und ermüdest langsamer."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist der korrekte CPR-Rhythmus für Erwachsene?",
                        options = listOf("15 Kompressionen : 1 Beatmung", "15 Kompressionen : 2 Beatmungen", "30 Kompressionen : 1 Beatmung", "30 Kompressionen : 2 Beatmungen"),
                        correctIndex = 3,
                        explanation = "30:2 ist der Standardrhythmus für Erwachsene – und für Laien auch bei Kindern. Nur speziell geschulte Helfer verwenden bei Kindern 15:2 (mit 5 initialen Beatmungen)."
                    ),
                    LessonStep.Complete(30)
                )
            ),
            Lesson(
                id = "l6",
                title = "AED & Beatmung",
                subtitle = "Defibrillator und Atemspende",
                emoji = "⚡",
                colorHex = 0xFF1CB0F6,
                xpReward = 25,
                estimatedMin = 4,
                steps = listOf(
                    LessonStep.Intro("⚡", "AED & Beatmung", "Ein AED kann das Herz wieder starten – lerne, wie du ihn benutzt"),
                    LessonStep.TextSlide(
                        emoji = "🤍",
                        title = "Was ist ein AED?",
                        content = "AED = Automatisierter Externer Defibrillator.\n\nDas Gerät erkennt automatisch, ob ein Schock nötig ist und gibt Anweisungen. Es kann JEDER bedienen – ohne Ausbildung!\n\nIn Österreich findest du AEDs in Bahnhöfen, Einkaufszentren, Schulen, Sportstätten und vielen öffentlichen Gebäuden. Der Standort steht oft auf dem AED-Finder: aed.roteskreuz.at",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wofür steht die Abkürzung \"AED\"?",
                        options = listOf("Automatisierter Erster Dienst", "Allgemeiner Erste-Hilfe-Dienst", "Automatisierter Externer Defibrillator", "Akuter Einsatz-Defibrillator"),
                        correctIndex = 2,
                        explanation = "AED = Automatisierter Externer Defibrillator. \"Extern\" = von außen auf den Körper angewendet."
                    ),
                    LessonStep.Ordering(
                        question = "In welcher Reihenfolge verwendest du den AED?",
                        items = listOf("Pads aufkleben", "AED einschalten (Deckel öffnen)", "Schock abgeben", "Anweisung beachten", "Abstand zum Patienten halten"),
                        correctOrder = listOf(1, 3, 0, 4, 2),
                        explanation = "Zuerst einschalten, dann die Anweisungen des AED beachten, Pads aufkleben, Abstand zum Patienten halten und erst dann den Schock auslösen."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Den AED darfst du nur benutzen, wenn du eine spezielle Ausbildung gemacht hast.",
                        correct = false,
                        explanation = "Falsch! AEDs sind für jeden gemacht. Sie erkennen selbst, ob ein Schock nötig ist. Einfach einschalten und Anweisungen folgen!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was machst du, wenn der AED sagt \"Kein Schock empfohlen\"?",
                        options = listOf("Sofort aufhören", "Den AED ausschalten und warten", "Mit CPR weitermachen", "Einen anderen AED holen"),
                        correctIndex = 2,
                        explanation = "\"Kein Schock\" heißt: Weiter CPR machen – der AED analysiert automatisch weiter."
                    ),
                    LessonStep.Complete(25)
                )
            )
        )
    )

    val module3 = Module(
        id = "mod3",
        title = "Bewusstlosigkeit",
        description = "Stabile Seitenlage & Atemwege",
        colorHex = 0xFF58CC02,
        colorDarkHex = 0xFF2E6E00,
        emoji = "💤",
        lessons = listOf(
            Lesson(
                id = "l7",
                title = "Stabile Seitenlage",
                subtitle = "Die Rettungsposition",
                emoji = "🛌",
                colorHex = 0xFF58CC02,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🛌", "Stabile Seitenlage", "So lagerst du eine bewusstlose Person sicher"),
                    LessonStep.TextSlide(
                        emoji = "💡",
                        title = "Wann stabile Seitenlage?",
                        content = "Bei einer bewusstlosen Person MIT normaler Atmung → stabile Seitenlage!\n\nNicht bei Herzstillstand (keine Atmung) → dort CPR!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wann bringst du eine Person in die stabile Seitenlage?",
                        options = listOf("Bei Herzstillstand", "Bei bewusstlos + normaler Atmung", "Bei leichtem Schwindel", "Immer als erstes"),
                        correctIndex = 1,
                        explanation = "Stabile Seitenlage NUR bei bewusstlos + normaler Atmung. Bei Herzstillstand sofort CPR!"
                    ),
                    LessonStep.TrueFalse(
                        statement = "Bei der stabilen Seitenlage muss der Mund nach oben zeigen.",
                        correct = false,
                        explanation = "Der Mund zeigt zur Seite oder leicht nach unten – damit Erbrochenes abfließen kann und die Atemwege frei bleiben."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was prüfst du nach dem Hindrehen in die stabile Seitenlage?",
                        options = listOf("Den Blutdruck", "Ob die Person lächelt", "Ob die Atemwege frei sind und die Atmung normal ist", "Die Körpertemperatur"),
                        correctIndex = 2,
                        explanation = "Nach der Umlagerung sofort prüfen: Atemwege frei? Normale Atmung vorhanden? Regelmäßig kontrollieren!"
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l8",
                title = "Atemwege freihalten",
                subtitle = "Kopf überstrecken & prüfen",
                emoji = "🌬️",
                colorHex = 0xFF76CC02,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🌬️", "Atemwege freihalten", "Freie Atemwege sind lebensnotwendig – so machst du sie frei"),
                    LessonStep.TextSlide(
                        emoji = "↗️",
                        title = "Kopf überstrecken",
                        content = "Lege eine Hand auf die Stirn, mit der anderen Hand das Kinn anheben.\n\nSo öffnen sich die Atemwege, weil die Zunge nach vorne kippt.\n\nDann: Schauen, Hören, Fühlen – max. 10 Sekunden!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie öffnest du bei einer bewusstlosen Person die Atemwege?",
                        options = listOf("Mund aufdrücken", "Kopf überstrecken und Kinn anheben", "Auf den Bauch drehen", "Arme hochheben"),
                        correctIndex = 1,
                        explanation = "Kopf überstrecken + Kinn anheben öffnet die Atemwege. Die Zunge, die sie blockiert, fällt dabei nach vorne."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Du solltest die Atmung einer bewusstlosen Person mehr als 20 Sekunden lang prüfen.",
                        correct = false,
                        explanation = "Maximal 10 Sekunden! Länger warten = verlorene Zeit. Wenn du unsicher bist: starte CPR."
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l9",
                title = "Krampfanfall",
                subtitle = "Richtig reagieren",
                emoji = "⚡",
                colorHex = 0xFF9B59B6,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("⚡", "Krampfanfall", "Was tun, wenn jemand einen Anfall bekommt? Ruhe bewahren!"),
                    LessonStep.TextSlide(
                        emoji = "🛡️",
                        title = "Schutz & Beobachten",
                        content = "Beim Krampfanfall:\n✅ Umgebung sichern (weiche Unterlage, Verletzungsgefahren entfernen)\n✅ Nicht festhalten!\n✅ Zeit messen (Anfallsdauer)\n✅ Nach dem Anfall: stabile Seitenlage",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.TrueFalse(
                        statement = "Du solltest eine Person während eines Krampfanfalls festhalten.",
                        correct = false,
                        explanation = "Falsch! Festhalten kann zu Verletzungen führen. Sichern, aber nicht festhalten. Den Anfall ablaufen lassen."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was steckst du NICHT in den Mund einer Person mit Krampfanfall?",
                        options = listOf("Nichts – absolut nichts", "Einen Löffel", "Ein Tuch", "Den eigenen Finger"),
                        correctIndex = 0,
                        explanation = "Niemals etwas in den Mund stecken! Die Person verschluckt die Zunge nicht – das ist ein Mythos."
                    ),
                    LessonStep.Complete(20)
                )
            )
        )
    )

    val module4 = Module(
        id = "mod4",
        title = "Blutungen & Wunden",
        description = "Blutungen stoppen und Wunden versorgen",
        colorHex = 0xFFE74C3C,
        colorDarkHex = 0xFFA93226,
        emoji = "🩹",
        lessons = listOf(
            Lesson(
                id = "l10",
                title = "Blutungen stoppen",
                subtitle = "Druck ist die beste Medizin",
                emoji = "🩸",
                colorHex = 0xFFE74C3C,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🩸", "Blutungen stoppen", "Mit der richtigen Technik kannst du starke Blutungen kontrollieren"),
                    LessonStep.TextSlide(
                        emoji = "👊",
                        title = "Direkter Druck",
                        content = "Die wichtigste Methode: DIREKTER DRUCK auf die Wunde!\n\n1. Sterilen Verband oder sauberes Tuch nehmen\n2. Fest auf die Wunde drücken\n3. Nicht loslassen – mindestens 10 Minuten!\n4. Verband wird rot? Einfach weiteren Verband drüber!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was machst du, wenn der erste Verband mit Blut durchtränkt ist?",
                        options = listOf("Verband wechseln und neu anfangen", "Einen weiteren Verband darüber anlegen", "Mehr Druck machen ohne Verband", "Aufhören und warten"),
                        correctIndex = 1,
                        explanation = "Nie den ersten Verband entfernen! Er hat wichtige Blutgerinnsel gebildet. Einfach einen weiteren Verband darüber legen."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Bei einer stark blutenden Wunde solltest du den blutgetränkten Verband entfernen und durch einen frischen ersetzen.",
                        correct = false,
                        explanation = "Falsch! Verband drüber, nicht wechseln. Das Entfernen würde Gerinnsel zerstören und die Blutung erneut starten."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wann ist ein Tourniquet angemessen?",
                        options = listOf(
                            "Bei kleinen Schnittwunden",
                            "Bei Gliedmaßen mit nicht kontrollierbarer, lebensbedrohlicher Blutung",
                            "Immer als erstes Mittel",
                            "Niemals in der Ersten Hilfe"
                        ),
                        correctIndex = 1,
                        explanation = "Tourniquet nur bei extremen Fällen: lebensbedrohliche Blutung an Arm/Bein, die mit direktem Druck nicht zu stoppen ist."
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l11",
                title = "Wunden versorgen",
                subtitle = "Richtig reinigen & verbinden",
                emoji = "🩹",
                colorHex = 0xFFE67E22,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🩹", "Wunden versorgen", "So behandelst du kleine Wunden richtig – ohne Infektion"),
                    LessonStep.TextSlide(
                        emoji = "💧",
                        title = "Reinigen & Abdecken",
                        content = "Schritte bei kleinen Wunden:\n1. Hände waschen!\n2. Wunde unter fließendem Wasser spülen\n3. Vorsichtig trockentupfen\n4. Desinfektion\n5. Steriles Pflaster oder Wundverband",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.TrueFalse(
                        statement = "Du solltest eine frische Wunde mit einem Wattepad abrubbeln, um sie zu reinigen.",
                        correct = false,
                        explanation = "Wattefasern bleiben in der Wunde! Benutze sterile Kompressen oder spüle mit Wasser. Tupfen, nicht reiben!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was bedeutet es, wenn eine Wunde gerötet, warm und geschwollen ist?",
                        options = listOf("Normal – heilt gut", "Zeichen einer Infektion – Arzt aufsuchen", "Nur ein Bluterguss", "Der Verband ist zu fest"),
                        correctIndex = 1,
                        explanation = "Rötung + Wärme + Schwellung + evtl. Eiter = Infektionszeichen. Arzt aufsuchen, da Antibiotika nötig sein können."
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l12",
                title = "Druckverband anlegen",
                subtitle = "Der Druckverband rettet Leben",
                emoji = "🎗️",
                colorHex = 0xFFC0392B,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🎗️", "Druckverband anlegen", "Ein Druckverband ist deine beste Waffe gegen starke Blutungen"),
                    LessonStep.TextSlide(
                        emoji = "🔄",
                        title = "Druckverband – Schritt für Schritt",
                        content = "1. Sterile Wundauflage auf die Wunde legen\n2. Druckkörper auf die Wundauflage\n3. Elastische Binde fest darum wickeln\n4. Fest fixieren – Verband soll Druck ausüben\n5. Auf arterielles Bluten prüfen (hellrotes, pulsierendes Blut = 144!)",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist der Unterschied zwischen hellrotem und dunkelrotem Blut?",
                        options = listOf("Kein Unterschied", "Hellrot = arteriell (Schlagader), dunkelrot = venös (Vene)", "Hellrot ist ungefährlich", "Dunkelrot kommt aus Arterien"),
                        correctIndex = 1,
                        explanation = "Hellrotes, spritzende Blut kommt aus Arterien (hoher Druck = gefährlich!). Dunkelrotes, fließendes Blut aus Venen."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Bei einem Druckverband sollte die Extremität nach Anlegen regelmäßig auf Durchblutung geprüft werden.",
                        correct = true,
                        explanation = "Richtig! Prüfe alle paar Minuten: Ist die Haut unterhalb des Verbandes warm und hat normale Farbe?"
                    ),
                    LessonStep.Complete(25)
                )
            )
        )
    )

    val module5 = Module(
        id = "mod5",
        title = "Verbrennungen",
        description = "Kühlen, schützen, retten",
        colorHex = 0xFFE67E22,
        colorDarkHex = 0xFFA04000,
        emoji = "🔥",
        lessons = listOf(
            Lesson(
                id = "l13",
                title = "Verbrennungsgrade",
                subtitle = "1°, 2°, 3° – was bedeutet das?",
                emoji = "🌡️",
                colorHex = 0xFFE67E22,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🌡️", "Verbrennungsgrade", "Lerne, wie schwer eine Verbrennung ist – das bestimmt die Behandlung"),
                    LessonStep.TextSlide(
                        emoji = "🔥",
                        title = "Die 3 Verbrennungsgrade",
                        content = "1. Grad: Rötung, Schmerzen, keine Blasen → Kühlen\n\n2. Grad: Blasenbildung, starke Schmerzen → Kühlen + Arzt!\n\n3. Grad: Weißlich/schwärzlich, kein Schmerz (Nerven zerstört) → NOTFALL → 144!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Welches Merkmal ist typisch für eine Verbrennung 2. Grades?",
                        options = listOf("Nur Rötung", "Blasenbildung und starke Schmerzen", "Keine Schmerzen", "Schwarze Haut"),
                        correctIndex = 1,
                        explanation = "Grad 2 = Blasen + starke Schmerzen. Grad 3 hat keine Schmerzen (Nerven zerstört) und ist schwarz/weiß."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Eine Verbrennung 3. Grades ist oft schmerzlos, weil die Nerven zerstört sind.",
                        correct = true,
                        explanation = "Richtig! Kein Schmerz bedeutet hier = sehr schwere Verbrennung. Sofort 144 anrufen!"
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l14",
                title = "Verbrennungen kühlen",
                subtitle = "Richtig kühlen spart Haut",
                emoji = "💧",
                colorHex = 0xFF3498DB,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("💧", "Verbrennungen kühlen", "Die richtige Kühlung mindert Schmerzen und verhindert tiefere Schäden"),
                    LessonStep.TextSlide(
                        emoji = "🚿",
                        title = "So kühlt man richtig",
                        content = "Verbrennungen sofort kühlen:\n✅ Kühles (nicht eiskaltes!) Wasser: 15-20°C\n✅ Mindestens 10 Minuten kühlen\n✅ Kleidung entfernen falls möglich\n✅ Blasen NICHT aufstechen!\n✅ Bei großen Flächen: Auskühlung verhindern!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist die ideale Temperatur für Kühlwasser bei Verbrennungen?",
                        options = listOf("0-5°C (eiskaltes Wasser)", "15-20°C (kühles Leitungswasser)", "35-40°C (körperwarm)", "50°C (heiß)"),
                        correctIndex = 1,
                        explanation = "Eiskaltes Wasser ist gefährlich! Kühles Leitungswasser 15-20°C für 10-20 Minuten."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Verbrennungsblasen solltest du aufstechen, damit die Wunde besser heilt.",
                        correct = false,
                        explanation = "Blasen NIEMALS aufstechen! Sie sind natürlicher Schutz gegen Infektionen. Aufstechen = Infektionsrisiko!"
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l15",
                title = "Chemische Verätzungen",
                subtitle = "Säuren & Laugen – Vorsicht!",
                emoji = "☠️",
                colorHex = 0xFF27AE60,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("☠️", "Chemische Verätzungen", "Chemikalien können schwere Schäden anrichten – schnelles Handeln ist entscheidend"),
                    LessonStep.TextSlide(
                        emoji = "⚠️",
                        title = "Erste Maßnahmen",
                        content = "Bei chemischen Verätzungen:\n1. EIGENSCHUTZ! (Handschuhe)\n2. Kontaminierte Kleidung entfernen\n3. Mit großen Mengen Wasser spülen (min. 15-20 Min.)\n4. 144 anrufen\n5. Chemikalie identifizieren",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.TrueFalse(
                        statement = "Bei einer Säureverbrennung solltest du als Gegenmittel Lauge auf die Wunde geben.",
                        correct = false,
                        explanation = "NIEMALS Neutralisationsversuche! Die Reaktion erzeugt Wärme und verschlimmert die Verletzung. Nur Wasser!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie lange spülst du eine chemische Verätzung mit Wasser?",
                        options = listOf("1-2 Minuten", "5 Minuten", "Mindestens 15-20 Minuten", "1 Stunde"),
                        correctIndex = 2,
                        explanation = "Mindestens 15-20 Minuten spülen! Kurzes Spülen reicht nicht – die Chemikalie muss vollständig verdünnt werden."
                    ),
                    LessonStep.Complete(25)
                )
            )
        )
    )
}
