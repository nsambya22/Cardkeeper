# Installierbare APK automatisch erstellen

## Einmalige Schritte

1. Öffne github.com und melde dich an.
2. Erstelle über **New repository** ein neues privates Repository, zum Beispiel `CardKeeper`.
3. Lade den vollständigen Inhalt dieses Ordners in das Repository hoch. Wichtig: Auch der versteckte Ordner `.github` muss enthalten sein.
4. Öffne im Repository den Reiter **Actions**.
5. Wähle links **Build installable APK**.
6. Klicke rechts auf **Run workflow** und danach nochmals auf **Run workflow**.
7. Öffne nach erfolgreichem Abschluss den ausgeführten Build.
8. Unter **Artifacts** erscheint `CardKeeper-installierbare-APK`.
9. Lade die ZIP-Datei herunter und entpacke sie. Darin befindet sich `app-debug.apk`.
10. Übertrage `app-debug.apk` auf dein Android-Smartphone und öffne sie zur Installation.

## Installation auf dem Smartphone

Android kann beim ersten Mal fragen, ob dein Browser oder Dateimanager Apps aus unbekannten Quellen installieren darf. Erlaube dies nur für die Installation und deaktiviere die Berechtigung anschließend wieder.

## Hinweis

Die erzeugte Debug-APK ist installierbar und für Tests geeignet. Für eine Veröffentlichung im Google Play Store ist zusätzlich eine signierte Release-Version erforderlich.
