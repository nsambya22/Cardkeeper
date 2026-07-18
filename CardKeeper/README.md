# CardKeeper – Visitenkarten-Scanner für Android

CardKeeper ist ein Android-MVP ähnlich dem Kernworkflow von CamCard:

- Visitenkarte mit CameraX fotografieren
- Text lokal auf dem Gerät mit Google ML Kit erkennen
- Name, Firma, Position, Telefon, E-Mail, Website und Adresse automatisch vorschlagen
- erkannte Angaben vor dem Speichern korrigieren
- Scan und Bild lokal in einer Room-Datenbank ablegen
- Kontakt optional direkt in das Android-Telefonbuch schreiben

## Starten

1. Ordner in Android Studio öffnen.
2. Falls Android Studio eine neuere kompatible Gradle-/Plugin-Version empfiehlt, die automatische Aktualisierung übernehmen.
3. Ein Android-Gerät mit Kamera verbinden (Android 8 oder neuer).
4. `app` starten und Kamera- sowie Kontaktberechtigung erlauben.

## Datenschutz

Die OCR läuft mit dem eingebetteten ML-Kit-Modell auf dem Gerät. Scans werden im privaten App-Verzeichnis gespeichert. Die App enthält keine Cloud-Synchronisierung und kein Tracking.

## Grenzen des MVP

Die automatische Feldzuordnung verwendet Regeln und kann ungewöhnliche Kartenlayouts nicht immer korrekt interpretieren. Vor dem Speichern wird deshalb immer eine Prüfansicht angezeigt. Für einen produktiven Store-Release wären außerdem Tests, Duplikaterkennung, Export/Backup, Datenschutztexte, App-Icon und optional eine Cloud-Synchronisierung sinnvoll.
