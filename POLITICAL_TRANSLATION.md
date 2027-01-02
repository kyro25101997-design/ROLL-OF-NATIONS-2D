# Offline Burmese political data

1. Export the source records: `python tools/translate_world_political.py export`
2. Install the translator: `python -m pip install deep-translator`
3. Translate all country fields: `python tools/translate_world_political.py translate`

The generated `app/src/main/assets/world_political_my.json` is loaded only for Burmese display. The English source records remain unchanged. Translation failures are written to `world_political_translation_failures.json` and displayed as a Burmese failure notice rather than silently leaving English text in the profile.

Google Translate is an external machine-translation service: review political titles, proper names, military terminology, and any failed fields before treating the translations as authoritative. The translation step requires internet access; the app itself reads the generated asset offline.
