# Google-Play-Eintrag — Deutsch

## App-Name (max. 30 Zeichen)

```
Chessomnia: Schach offline
```

## Kurzbeschreibung (max. 80 Zeichen)

```
Schach zu zweit oder gegen den Computer. Gratis, ohne Werbung, offline.
```

## Vollständige Beschreibung (max. 4000 Zeichen)

```
Schach gratis und ohne Werbung: Chessomnia macht aus deinem Tablet oder Handy ein Schachbrett. Spiele zu zweit an einem Gerät, einander gegenüber wie am echten Brett — oder allein gegen den Schachcomputer. Ohne Internet, ohne Konto, ohne Anmeldung.


KOSTENLOS. OHNE WERBUNG. OHNE KONTO. OHNE TRACKING.

Keine Werbung, keine In-App-Käufe, nichts zum Freischalten. Keine Testphase, keine Anmeldung, keine E-Mail-Adresse: installieren und Schach spielen.

Die App hält keine Android-Berechtigung — nicht einmal Internetzugriff. Sie kann technisch nichts senden. Deine Partien verlassen das Gerät nie. Nachprüfbar: Chessomnia ist quelloffen.


SCHACH OFFLINE SPIELEN

Alles läuft auf deinem Gerät, auch der Computergegner. Im Flugzeug, im Zug, im Keller, im Zelt: kein Unterschied.


SCHACH ZU ZWEIT AN EINEM GERÄT

Leg das Tablet flach auf den Tisch und setzt euch gegenüber. Chessomnia übernimmt, was ein Holzbrett nicht kann:

• Es kennt jede Schachregel, auch Rochade, en passant, Umwandlung, 50-Züge-Regel, dreifache Stellungswiederholung und unzureichendes Material.
• Es lässt keinen unerlaubten Zug zu und übersieht kein Matt und kein Patt.
• Es lässt die Figuren stehen, wo sie stehen, wenn das Gerät einschläft.


SCHACH GEGEN DEN COMPUTER

Wenn niemand da ist, spielt das Gerät mit — in der Farbe deiner Wahl. Vier Stufen, von kinderleicht bis Vereinsspieler:

• Die schwächste Stufe ist für Kinder und Anfänger: Sie spielt ordentlich, übersieht aber das meiste, was du hängen lässt.
• Die stärkste Stufe ist ein Vereinsspieler — mit Absicht nicht so stark, wie ein Schachcomputer sein könnte. Ein Gegner, den niemand schlagen kann, macht keinen Spaß.

Nimmst du einen Zug zurück, bist du wieder am Zug und nicht der Computer. Der Gegner zieht und sagt kein Wort über deine Stellung.


SCHACH LERNEN

Figur antippen — und jedes Feld, auf das sie ziehen darf, wird markiert. Rochade und en passant sind eigens hervorgehoben, denn genau die übersehen Anfänger. Die Hilfen lassen sich abschalten, sobald du sie nicht mehr brauchst.

Was es nie geben wird: einen Zugvorschlag oder einen Balken, der dir sagt, wer besser steht. Das herauszufinden ist das Spiel.


GEBAUT FÜR EIN GERÄT, DAS FLACH AUF DEM TISCH LIEGT

Am schönsten auf einem Tablet, auf dem Handy genauso — das Brett wird kleiner, sonst ändert sich nichts.

• Uhr, Status und Knöpfe gibt es zweimal, je an einer Tischkante — niemand liest verkehrt herum.
• Die Figuren des Gegenübers werden gedreht gezeichnet.
• „Brett drehen" dreht das Brett an Ort und Stelle, statt dass jemand das Gerät hochheben muss.
• Rückfragen und der Umwandlungsdialog drehen sich zu dem, der sie ausgelöst hat.
• Am Partieende verdeckt nichts das Brett. Nach einem Matt siehst du, warum: Der markierte König und der hervorgehobene letzte Zug sind die Antwort.


EINE SCHACHUHR, DIE INFORMIERT STATT ZU RICHTEN

Die Uhr zählt aufwärts und zeigt, wie lange jeder insgesamt nachgedacht hat. Sie läuft nie ab und beendet nie eine Partie. Wer sie nicht mag, schaltet sie ab. Beim Zurücknehmen kommt auch die Bedenkzeit zurück.


FEHLER MELDEN, QUELLOFFEN

Sollte doch einmal etwas nicht stimmen: „Fehler melden" erzeugt den Text, mit dem sich die Stellung nachstellen lässt.

Chessomnia steht unter der Apache-2.0-Lizenz. Nachlesen, selbst bauen, weiterentwickeln:
https://github.com/alramlechner/Chessomnia
```

## Hinweis zur Pflege

Die deutsche Fassung ist eine eigenständige Übersetzung, keine wörtliche. Wird
`listing-en.md` inhaltlich geändert, muss diese Datei mitgezogen werden — der
Play-Eintrag zeigt beide Sprachen nebeneinander, und ein Auseinanderlaufen fällt
Nutzern auf.

⚠️ **Play zählt Zeichen, und die Grenzen sind hart:** 30 für den Namen, 80 für
die Kurz-, 4000 für die Vollbeschreibung. Die deutsche Vollbeschreibung ist die
knappere der beiden — deutsche Sätze sind länger. Vor dem Einfügen in die
Console nachzählen:

```bash
python3 - <<'EOF'
import re, pathlib
for f in ("store/listing-en.md", "store/listing-de.md", "store/listing-es.md"):
    b = re.findall(r"```\n(.*?)\n```", pathlib.Path(f).read_text(), re.S)
    print(f, "kurz", len(b[1]), "voll", len(b[2]))
EOF
```
