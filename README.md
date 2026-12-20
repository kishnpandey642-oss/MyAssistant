# MyAssistant — Phase 1 (Mobile + GitHub Actions APK Build)

PC ya Android Studio ki zaroorat nahi hai. Seedha phone se aise APK banao:

1. **GitHub account kholo** (github.com) aur **New repository** banao (naam rakho `MyAssistant`, Public ya Private).
2. **Files upload karo:** Is zip ko phone ke File Manager (ya ZArchiver) se extract karo, aur `MyAssistant` ke andar ki saari files aur folders (`.github` folder zaroor!) GitHub repo mein upload karo.
   - *Tip:* GitHub par `.github/workflows/build.yml` manually add karne ke liye: **Add file → Create new file** → file name likho `.github/workflows/build.yml` → content paste karke **Commit** karo.
3. **Actions tab kholo:** Repo mein **Actions** par jao → **Build MyAssistant APK** par click karo → **Run workflow** dabao (agar khud start na hua ho).
4. **APK download karo:** 3–5 minute mein green tick aayega. Us run par click karke neeche **Artifacts** se **`MyAssistant-debug-apk`** download karo, extract karke `app-debug.apk` phone mein install kar lo.
5. **Setup:** App kholo → Mic permission allow karo → Top-right **Settings** icon mein apni **Gemini API key** daalo aur bolo!
