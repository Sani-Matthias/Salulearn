package com.example.data.catalog

import com.example.model.Lesson
import com.example.model.LessonStep
import com.example.model.Module
import com.example.model.TextSlideStyle

internal object LessonsPart2 {
    val module6 = Module(
        id = "mod6",
        title = "Knochen & Gelenke",
        description = "Frakturen erkennen und versorgen",
        colorHex = 0xFF9B59B6,
        colorDarkHex = 0xFF6C3483,
        emoji = "🦴",
        lessons = listOf(
            Lesson(
                id = "l16",
                title = "Frakturen erkennen",
                subtitle = "Gebrochen oder nur geschwollen?",
                emoji = "🦴",
                colorHex = 0xFF9B59B6,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🦴", "Frakturen erkennen", "Lerne, wie du einen Knochenbruch von einer Prellung unterscheidest"),
                    LessonStep.TextSlide(
                        emoji = "🔍",
                        title = "Anzeichen eines Knochenbruchs",
                        content = "Typische Zeichen:\n• Starke Schmerzen, besonders beim Bewegen\n• Schwellung und Bluterguss\n• Sichtbare Verformung oder Fehlstellung\n• Bewegungseinschränkung\n\n→ Im Zweifel: Behandle es wie eine Fraktur!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist KEIN typisches Zeichen für einen Knochenbruch?",
                        options = listOf("Starke lokale Schmerzen", "Schwellung und Bluterguss", "Fieber und Schüttelfrost", "Sichtbare Verformung"),
                        correctIndex = 2,
                        explanation = "Fieber und Schüttelfrost deuten eher auf eine Infektion hin. Knochenbrüche verursachen lokale Symptome, kein Fieber."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Im Zweifel solltest du einen möglichen Knochenbruch immer wie eine echte Fraktur behandeln.",
                        correct = true,
                        explanation = "Richtig! Wenn du unsicher bist ob Prellung oder Bruch → behandle es als Bruch."
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l17",
                title = "Schienung",
                subtitle = "Knochen ruhig stellen",
                emoji = "🩼",
                colorHex = 0xFF7F8C8D,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🩼", "Schienung", "Eine gute Schiene verhindert weitere Verletzungen – so geht's richtig"),
                    LessonStep.TextSlide(
                        emoji = "📐",
                        title = "Schiene anlegen",
                        content = "Grundregeln beim Schienen:\n✅ Gelenk ober- und unterhalb des Bruchs einschließen\n✅ In der Position lassen, in der gefunden\n✅ Polsterung zwischen Schiene und Haut\n✅ Durchblutung nach dem Anlegen prüfen\n❌ Nie versuchen, den Knochen zu richten!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.TrueFalse(
                        statement = "Einen Knochen solltest du vor dem Schienen gerade richten.",
                        correct = false,
                        explanation = "NIEMALS selbst richten! Das kann Gefäße und Nerven verletzen. In der vorgefundenen Position schienen."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was prüfst du nach dem Anlegen einer Schiene?",
                        options = listOf("Ob der Knochen gerade ist", "Puls, Bewegung und Sensibilität unterhalb der Schiene", "Die Außentemperatur", "Den Blutdruck"),
                        correctIndex = 1,
                        explanation = "Nach dem Schienen: Durchblutung (Puls), Motorik (Bewegung) und Sensibilität (Gefühl) unterhalb prüfen!"
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l18",
                title = "Die PECH-Regel",
                subtitle = "Für Prellungen & Verstauchungen",
                emoji = "🧊",
                colorHex = 0xFF1ABC9C,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🧊", "Die PECH-Regel", "PECH ist ein einfaches Schema für Sportverletzungen und Verstauchungen"),
                    LessonStep.TextSlide(
                        emoji = "❄️",
                        title = "PECH – Was bedeutet das?",
                        content = "P – PAUSE (Belastung stoppen)\nE – EIS (Kühlen: Kältebeutel, Kühlpack)\nC – COMPRESSION (elastischen Verband anlegen)\nH – HOCHLAGERN (betroffene Körperstelle hochhalten)\n\nBei: Verstauchungen, Prellungen, Muskelzerrungen",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.Ordering(
                        question = "In welcher Reihenfolge wendest du die PECH-Regel an?",
                        items = listOf(
                            "Hochlagern der betroffenen Extremität",
                            "Pause – Belastung stoppen",
                            "Eis auflegen (gekühlt, nicht direkt auf Haut)",
                            "Compression durch elastischen Verband"
                        ),
                        correctOrder = listOf(1, 2, 3, 0),
                        explanation = "P-E-C-H in dieser Reihenfolge! Pause zuerst, dann Kühlen, dann Kompression, dann Hochlagern."
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie lange kannst du Eis bei der PECH-Regel auflegen?",
                        options = listOf("Kontinuierlich bis der Schmerz weg ist", "Maximal 20 Minuten, dann Pause", "1 Minute pro Stunde", "Niemals – Eis ist gefährlich"),
                        correctIndex = 1,
                        explanation = "Max. 20 Min. Eis, dann mindestens 20 Min. Pause. Direktes Eis auf der Haut kann Erfrierungen verursachen!"
                    ),
                    LessonStep.Complete(20)
                )
            )
        )
    )

    val module7 = Module(
        id = "mod7",
        title = "Allergien & Asthma",
        description = "Anaphylaxie und Atemnotfälle",
        colorHex = 0xFFF39C12,
        colorDarkHex = 0xFFB7770D,
        emoji = "🤧",
        lessons = listOf(
            Lesson(
                id = "l19",
                title = "Anaphylaxie",
                subtitle = "Der allergische Schock",
                emoji = "🚨",
                colorHex = 0xFFF39C12,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🚨", "Anaphylaxie", "Eine schwere allergische Reaktion kann lebensbedrohlich sein – handle sofort!"),
                    LessonStep.TextSlide(
                        emoji = "⚠️",
                        title = "Zeichen der Anaphylaxie",
                        content = "Anaphylaxie-Zeichen:\n• Hautausschlag, Juckreiz\n• Schwellung (besonders Lippen, Zunge, Hals)\n• Atemnot, pfeifende Atmung\n• Erbrechen, Übelkeit\n• Kreislaufkollaps, Bewusstlosigkeit\n\nBesonders gefährlich: Schwellung der Atemwege!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist bei Anaphylaxie das lebensbedrohlichste Symptom?",
                        options = listOf("Hautjucken", "Schwellung der Atemwege (Erstickungsgefahr)", "Übelkeit", "Schwindel"),
                        correctIndex = 1,
                        explanation = "Schwellung der Atemwege kann zur vollständigen Blockade führen – das ist das akut lebensbedrohliche Symptom!"
                    ),
                    LessonStep.TrueFalse(
                        statement = "Bei einem anaphylaktischen Schock solltest du zuerst warten, ob die Symptome von selbst besser werden.",
                        correct = false,
                        explanation = "NIEMALS warten! Sofort 144 und EpiPen anwenden. Anaphylaxie kann in Minuten tödlich sein."
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l20",
                title = "EpiPen anwenden",
                subtitle = "Adrenalin rettet Leben",
                emoji = "💉",
                colorHex = 0xFFE74C3C,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("💉", "EpiPen anwenden", "Der EpiPen ist das wichtigste Mittel gegen schwere allergische Reaktionen"),
                    LessonStep.TextSlide(
                        emoji = "📋",
                        title = "EpiPen – Schritt für Schritt",
                        content = "1. EpiPen aus dem Behälter nehmen\n2. Kappe entfernen (blauer Sicherheitsclip raus)\n3. Fest in den Außenoberschenkel (auch durch Kleidung!)\n4. Ca. 10 Sekunden halten\n5. Massieren\n6. Immer 144 anrufen – EpiPen ist nur erste Hilfe!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wo injizierst du den EpiPen?",
                        options = listOf("In den Arm", "In den Außenoberschenkel", "In den Bauch", "In den Rücken"),
                        correctIndex = 1,
                        explanation = "Außenoberschenkel – größter Muskel, gut erreichbar, auch durch Kleidung injizierbar."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Nach der Anwendung des EpiPens ist der Notfall vorbei und man muss keinen Arzt aufsuchen.",
                        correct = false,
                        explanation = "Falsch! Der EpiPen wirkt nur 15-20 Minuten. Danach kann die Reaktion zurückkommen. Immer ins Krankenhaus!"
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l21",
                title = "Asthmaanfall",
                subtitle = "Atemnot richtig behandeln",
                emoji = "🫁",
                colorHex = 0xFF3498DB,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🫁", "Asthmaanfall", "Asthma ist häufig – lerne, wie du bei einem Anfall richtig hilfst"),
                    LessonStep.TextSlide(
                        emoji = "💨",
                        title = "Sofortmaßnahmen",
                        content = "Bei einem Asthmaanfall:\n✅ Betroffene Person beruhigen\n✅ Aufrechte Sitzposition (Kutscher-Sitz)\n✅ Atemübungen (Lippenbremse)\n✅ Inhalator (Asthmaspray) benutzen lassen\n✅ Bei schweren Anfällen: 144!",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "In welcher Position sollte eine Person mit Asthmaanfall sitzen?",
                        options = listOf("Flach auf dem Rücken", "Aufrecht oder leicht nach vorne gebeugt (Kutscher-Sitz)", "Auf dem Bauch", "Es ist egal"),
                        correctIndex = 1,
                        explanation = "Aufrechte Position oder Kutscher-Sitz erleichtert die Atmung erheblich!"
                    ),
                    LessonStep.TrueFalse(
                        statement = "Du solltest den Betroffenen beim Asthmaanfall zum Hinlegen bringen.",
                        correct = false,
                        explanation = "Falsch! Hinlegen verschlechtert die Atmung. Aufrecht sitzen oder Kutscher-Sitz ist die richtige Position."
                    ),
                    LessonStep.Complete(20)
                )
            )
        )
    )

    val module8 = Module(
        id = "mod8",
        title = "Herz & Gehirn",
        description = "Schlaganfall & Herzinfarkt",
        colorHex = 0xFF2C3E50,
        colorDarkHex = 0xFF1A252F,
        emoji = "🧠",
        lessons = listOf(
            Lesson(
                id = "l22",
                title = "Schlaganfall erkennen",
                subtitle = "FAST-Test kann Leben retten",
                emoji = "🧠",
                colorHex = 0xFF2C3E50,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🧠", "Schlaganfall erkennen", "Beim Schlaganfall zählt jede Minute – erkenne die Zeichen sofort!"),
                    LessonStep.TextSlide(
                        emoji = "⚡",
                        title = "Der FAST-Test",
                        content = "F – FACE: Gesichtshälfte hängend/schief? Lächeln lassen!\nA – ARMS: Arm heben? Ein Arm sackt ab?\nS – SPEECH: Sprechen? Nuscheln, falsche Wörter?\nT – TIME: Sofort 144 anrufen!\n\nEin positiver Test → Verdacht auf Schlaganfall → KEINE Zeit verlieren!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was bedeutet das \"A\" im FAST-Test?",
                        options = listOf("Alter des Betroffenen", "Arme – Können beide Arme gehoben werden?", "Aufmerksamkeit prüfen", "Atmung überprüfen"),
                        correctIndex = 1,
                        explanation = "A = Arms. Bitte die Person, beide Arme zu heben. Sinkt ein Arm ab, ist das ein Schlaganfall-Zeichen."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Beim Schlaganfall darf man warten, ob die Symptome von selbst verschwinden.",
                        correct = false,
                        explanation = "NIEMALS warten! Jede Minute sterben ca. 2 Millionen Nervenzellen. \"Time is brain!\""
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l23",
                title = "Herzinfarkt",
                subtitle = "Zeichen erkennen & handeln",
                emoji = "💗",
                colorHex = 0xFFC0392B,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("💗", "Herzinfarkt", "Ein Herzinfarkt kann jeden treffen – erkenne die Zeichen und rette Leben"),
                    LessonStep.TextSlide(
                        emoji = "💔",
                        title = "Herzinfarkt-Zeichen",
                        content = "Typische Zeichen:\n• Heftiger Brustschmerz (dumpf, drückend, wie Stein)\n• Ausstrahlung in Arm, Kiefer, Rücken\n• Atemnot und Schweißausbruch\n• Übelkeit, Todesangst\n\nAtypisch (häufig bei Frauen): nur Oberbauchschmerzen, Übelkeit, Erschöpfung!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Wie wird der Brustschmerz beim Herzinfarkt typischerweise beschrieben?",
                        options = listOf("Stechend wie ein Messer", "Dumpf, drückend, wie ein Stein auf der Brust", "Brennend wie Sodbrennen", "Kurz und blitzartig"),
                        correctIndex = 1,
                        explanation = "Klassisch: dumpfer, drückender, anhaltender Schmerz. Aber viele Herzinfarkte verlaufen atypisch!"
                    ),
                    LessonStep.TrueFalse(
                        statement = "Herzinfarkt-Symptome bei Frauen sind oft atypisch und unterscheiden sich von der Lehrbuch-Darstellung.",
                        correct = true,
                        explanation = "Richtig! Frauen haben oft keine Brustschmerzen – stattdessen Übelkeit, Rückenschmerzen, extreme Müdigkeit."
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l24",
                title = "FAST-Test üben",
                subtitle = "Teste dein Wissen!",
                emoji = "⏱️",
                colorHex = 0xFF16A085,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("⏱️", "FAST üben", "Festige dein Wissen über den FAST-Test mit praktischen Übungen"),
                    LessonStep.MultipleChoice(
                        question = "Dein Freund lächelt schief und ein Mundwinkel hängt herunter. Was tust du?",
                        options = listOf("Er macht einen Witz", "Verdacht auf Schlaganfall – FAST-Test durchführen!", "Wahrscheinlich ein Zahnproblem", "Nicht schlimm, beobachten"),
                        correctIndex = 1,
                        explanation = "Gesichtshälfte hängt = klassisches Schlaganfall-Zeichen (F in FAST). Sofort weitertesten und ggf. 144!"
                    ),
                    LessonStep.Ordering(
                        question = "Führe den FAST-Test in der richtigen Reihenfolge durch:",
                        items = listOf(
                            "SPEECH – Sprechen/Nuscheln prüfen",
                            "TIME – Sofort 144 anrufen",
                            "FACE – Gesicht prüfen (Lächeln lassen)",
                            "ARMS – Arme heben lassen"
                        ),
                        correctOrder = listOf(2, 3, 0, 1),
                        explanation = "F-A-S-T: Face → Arms → Speech → Time (144!). Wenn auch nur ein Test positiv: Schlaganfall-Verdacht!"
                    ),
                    LessonStep.TrueFalse(
                        statement = "Nur wenn ALLE FAST-Tests positiv sind, rufst du 144 an.",
                        correct = false,
                        explanation = "Falsch! SCHON EIN positiver Test reicht aus für den Notruf. Im Zweifel anrufen!"
                    ),
                    LessonStep.Complete(20)
                )
            )
        )
    )

    val module9 = Module(
        id = "mod9",
        title = "Ersticken & Ertrinken",
        description = "Schnell reagieren rettet Leben",
        colorHex = 0xFF2980B9,
        colorDarkHex = 0xFF1A5276,
        emoji = "🌊",
        lessons = listOf(
            Lesson(
                id = "l25",
                title = "Ersticken beim Erwachsenen",
                subtitle = "Heimlich-Manöver",
                emoji = "😮‍💨",
                colorHex = 0xFF2980B9,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("😮‍💨", "Ersticken beim Erwachsenen", "Ein Fremdkörper in den Atemwegen ist ein Notfall – du kannst helfen!"),
                    LessonStep.TextSlide(
                        emoji = "👊",
                        title = "Rückenschläge & Heimlich",
                        content = "Bei Ersticken (Person kann nicht husten/sprechen):\n1. Aufforderung: kräftig husten!\n2. 5 kräftige Schläge zwischen die Schulterblätter\n3. Hilft nicht? → 5 Heimlich-Stöße:\n   - Hinter die Person stellen\n   - Faust unter Brustbein, Zweite Hand drüber\n   - Kräftig nach innen-oben stoßen",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Bei Verdacht auf Fremdkörper in den Atemwegen: Was machst du zuerst?",
                        options = listOf("Sofort Heimlich anwenden", "144 anrufen und warten", "Auffordern zu husten", "Finger in den Mund stecken"),
                        correctIndex = 2,
                        explanation = "Zuerst: Kräftiger Husten ist das effektivste Mittel! Erst wenn das nicht hilft → Rückenschläge → Heimlich."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Das Heimlich-Manöver kann bei Schwangeren genau so angewendet werden wie bei anderen Erwachsenen.",
                        correct = false,
                        explanation = "Falsch! Bei Schwangeren → Brustdrücke statt Bauchstöße, um das Ungeborene zu schützen."
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l26",
                title = "Säugling erstickt",
                subtitle = "Kleinkinder brauchen andere Technik",
                emoji = "👶",
                colorHex = 0xFFE74C3C,
                xpReward = 25,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("👶", "Säugling erstickt", "Bei Babys ist eine andere Technik nötig – Heimlich ist falsch!"),
                    LessonStep.TextSlide(
                        emoji = "🍼",
                        title = "Technik für Säuglinge",
                        content = "Für Säuglinge (< 1 Jahr):\n1. Baby bäuchlings auf deinen Unterarm legen\n2. 5 Rückenschläge (zwischen Schulterblätter)\n3. Umdrehen, 5 Bruststöße (2 Finger, Mitte Brustbein)\n4. NIEMALS Heimlich-Manöver!\n5. Fremdkörper SICHTBAR? → Entfernen. Nie blind suchen!",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.TrueFalse(
                        statement = "Das Heimlich-Manöver (Bauchstöße) ist auch bei Säuglingen anwendbar.",
                        correct = false,
                        explanation = "NIEMALS bei Säuglingen! Die Bauchstöße können innere Organe verletzen. Bei Babys: Rückenschläge + Bruststöße."
                    ),
                    LessonStep.MultipleChoice(
                        question = "In welcher Position hältst du den Säugling bei Rückenschlägen?",
                        options = listOf(
                            "Aufrecht stehend",
                            "Bäuchlings auf deinem Unterarm, Kopf leicht nach unten",
                            "Auf dem Rücken auf dem Boden",
                            "Aufrecht auf deiner Schulter"
                        ),
                        correctIndex = 1,
                        explanation = "Bäuchlings auf dem Unterarm, Kopf leicht tiefer als Körper. So nutzt du die Schwerkraft beim Rückenschlag."
                    ),
                    LessonStep.Complete(25)
                )
            ),
            Lesson(
                id = "l27",
                title = "Ertrinken",
                subtitle = "Retten ohne sich zu gefährden",
                emoji = "🏊",
                colorHex = 0xFF2471A3,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🏊", "Ertrinken", "Beim Ertrinken kommt Eigenschutz zuerst – dann Retten"),
                    LessonStep.TextSlide(
                        emoji = "🪢",
                        title = "Retten mit Abstand",
                        content = "Ertrinken-Erste-Hilfe:\n1. Laut um Hilfe rufen / 144\n2. EIGENSCHUTZ! Nicht leichtfertig ins Wasser!\n3. \"Reach, Throw, Row, Don't Go\" (erst aus dem Trockenen retten)\n4. Seil, Ast, Kleidung hinhalten\n5. Nach der Rettung: Bewusstsein & Atmung prüfen, CPR falls nötig",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.TrueFalse(
                        statement = "Du solltest sofort ins Wasser springen, um eine ertrinkende Person zu retten.",
                        correct = false,
                        explanation = "GEFÄHRLICH! Ertrinkende können Retter unter Wasser ziehen. Erst aus dem Trockenen retten!"
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was machst du mit einer geretteten Person aus dem Wasser?",
                        options = listOf(
                            "Wasser aus der Lunge drücken",
                            "In stabile Seitenlage, wenn sie atmet",
                            "Sofort CPR beginnen egal was",
                            "Trocknen und wärmen – sonst nichts"
                        ),
                        correctIndex = 1,
                        explanation = "Wenn die Person atmet → stabile Seitenlage + warmhalten. Wenn sie nicht atmet → CPR!"
                    ),
                    LessonStep.Complete(20)
                )
            )
        )
    )

    val module10 = Module(
        id = "mod10",
        title = "Schock & psychische Erste Hilfe",
        description = "Krisen bewältigen und Schock behandeln",
        colorHex = 0xFF6C5CE7,
        colorDarkHex = 0xFF4A3AB5,
        emoji = "🧘",
        lessons = listOf(
            Lesson(
                id = "l28",
                title = "Schock erkennen",
                subtitle = "Was ist ein Kreislaufschock?",
                emoji = "😰",
                colorHex = 0xFF6C5CE7,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("😰", "Schock erkennen", "Ein Schock ist ein medizinischer Notfall – kein psychisches Erschrecken!"),
                    LessonStep.TextSlide(
                        emoji = "⚡",
                        title = "Schock-Zeichen",
                        content = "Beim Kreislaufschock bekommt das Gewebe zu wenig Sauerstoff.\n\nZeichen:\n• Blässe, Kaltschweißigkeit\n• Schneller, schwacher Puls\n• Beschleunigte, flache Atmung\n• Unruhe, Angst, Verwirrtheit\n• Ggf. Bewusstlosigkeit",
                        style = TextSlideStyle.WARNING
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist KEIN typisches Zeichen eines Kreislaufschocks?",
                        options = listOf("Blässe und Kaltschweißigkeit", "Roter Kopf und langsamer Puls", "Schneller, schwacher Puls", "Unruhe und Verwirrtheit"),
                        correctIndex = 1,
                        explanation = "Roter Kopf und langsamer Puls passen nicht zum Schock. Schock = blass, kalt, schneller schwacher Puls."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Beim Schock solltest du den Betroffenen aufrecht hinsetzen.",
                        correct = false,
                        explanation = "Falsch! Bei Schock → Schocklagerung: flach hinlegen, Beine 30-45 cm hochlagern."
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l29",
                title = "Schock behandeln",
                subtitle = "Richtige Lagerung & Wärme",
                emoji = "🛏️",
                colorHex = 0xFF00B894,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🛏️", "Schock behandeln", "Schocklagerung und Wärme können Leben retten"),
                    LessonStep.TextSlide(
                        emoji = "🦵",
                        title = "Die Schocklagerung",
                        content = "Schocklagerung:\n1. Person flach auf den Rücken legen\n2. Beine 30-45 cm hochlagern (Blut zum Herzen)\n3. Warm halten (Decke)\n4. Beruhigen und nicht allein lassen\n5. 144 – Schock ist immer ein Notfall!\n6. Nichts essen/trinken lassen",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Warum werden beim Schock die Beine hochgelagert?",
                        options = listOf("Um Beinschmerzen zu lindern", "Damit das Blut zum Herzen und Gehirn fließt", "Für mehr Komfort", "Um Thrombosen zu verhindern"),
                        correctIndex = 1,
                        explanation = "Hochlagern verbessert den venösen Rückfluss – mehr Blut kommt zum Herzen → bessere Versorgung lebenswichtiger Organe."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Eine Person im Schock darf Wasser trinken, wenn sie sehr durstig ist.",
                        correct = false,
                        explanation = "Niemals! Im Schock könnte eine Operation nötig werden. Nichts essen oder trinken – Aspirationsgefahr!"
                    ),
                    LessonStep.Complete(20)
                )
            ),
            Lesson(
                id = "l30",
                title = "Psychologische Erste Hilfe",
                subtitle = "Helfen auch ohne Verbandkasten",
                emoji = "🤝",
                colorHex = 0xFFA29BFE,
                xpReward = 20,
                estimatedMin = 3,
                steps = listOf(
                    LessonStep.Intro("🤝", "Psychologische Erste Hilfe", "Nach einem Trauma kann emotionale Unterstützung Leben retten"),
                    LessonStep.TextSlide(
                        emoji = "💬",
                        title = "So hilfst du emotional",
                        content = "So hilfst du:\n✅ Da sein – nicht allein lassen\n✅ Reden lassen – aktiv zuhören\n✅ Nicht bagatellisieren\n✅ Praktisch helfen (Decke, Wasser, Telefon)\n✅ Professionelle Hilfe organisieren\n❌ Nicht bedrängen oder Ratschläge geben",
                        style = TextSlideStyle.INFO
                    ),
                    LessonStep.MultipleChoice(
                        question = "Was ist NICHT hilfreich bei der psychologischen Ersten Hilfe?",
                        options = listOf(
                            "Da sein und Zuhören",
                            "Praktisch helfen",
                            "\"Stell dich nicht so an, andere haben Schlimmeres erlebt\"",
                            "Professionelle Hilfe organisieren"
                        ),
                        correctIndex = 2,
                        explanation = "Vergleiche und Bagatellisieren sind schädlich! Zuhören ohne zu bewerten ist das Wichtigste."
                    ),
                    LessonStep.TrueFalse(
                        statement = "Nach einem Notfall ist es wichtig, die betroffene Person sofort über alle Details zu befragen.",
                        correct = false,
                        explanation = "Falsch! Intensives Befragen kann traumatisierend wirken. Nur was die Person von selbst erzählt!"
                    ),
                    LessonStep.Complete(20)
                )
            )
        )
    )
}
