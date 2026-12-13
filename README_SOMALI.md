# Health AI — Android bilowga ah

Mashruucan waa **Android Studio source project**, mana aha APK hore loo compile-gareeyay.

## Sida loo dhiso APK
1. Kombiyuutar ku rakib Android Studio (Android SDK iyo JDK 17).
2. Android Studio ka dooro **Open**, kadib dooro folder-ka `HealthAI_Android`.
3. Sug Gradle Sync inuu dhammaado.
4. Dooro **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK-ga waxaa laga heli karaa `app/build/outputs/apk/debug/app-debug.apk`.
6. Ku rakib Samsung-kaaga, kadib oggolow Activity Recognition marka app-ku ku weydiiyo.

## Waxa noocan ku jira
- Android app native ah oo leh dashboard.
- Tallaabooyin automatic ah haddii telefoonku leeyahay hardware Step Counter oo oggolaanshahana la bixiyo.
- Biyo, hurdo, iyo jimicsi gacanta lagu diiwaangeliyo.
- Xogta manual-ka waxaa lagu kaydiyaa telefoonka (SharedPreferences).

## Xaddidaadaha hadda jira
- Tirinta sensor-ka waxay dib uga bilaabataa baseline-ka marka app-ka markii ugu horreysay la furo; noocan koowaad weli ma laha day-boundary reset sax ah ama background tracking joogto ah.
- Ma jiro xiriir Health Connect / Samsung Health.
- AI online ah weli kuma xirna; qaybta AI waxay u baahan tahay API server iyo API key gaar ah. Ha gelin API key gudaha app-ka.
- App-ku ma cabbiro garaaca wadnaha, cadaadiska dhiigga, ama oksijiinta; mana bixinayo ogaanshaha cudur ama daaweyn.
- Xogta caafimaadka waa gaar. Ku tijaabi xog aan xasaasi ahayn, hana la wadaagin qof kale.

## Fiiro gaar ah
Mashruuca waxaa loo dejiyey `compileSdk 36`, `minSdk 26`. Android Studio wuxuu u baahan karaa inuu soo dejiyo Gradle iyo SDK packages.
