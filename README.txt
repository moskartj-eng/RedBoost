RED BOOST - Fabric 1.21.11 (Client)

BAUEN
1. JDK 21 installieren.
2. Auf https://fabricmc.net/develop die Versionen fuer 1.21.11 ansehen und in
   gradle.properties eintragen (yarn_mappings, loader_version, fabric_version, loom_version).
3. Einfachster Weg: Template von fabricmc.net/develop herunterladen (Gradle-Wrapper!),
   dann src/ und fabric.mod.json aus diesem Ordner hineinkopieren.
4. ./gradlew build  ->  build/libs/redboost-1.0.0.jar in den mods-Ordner.

BENUTZUNG
- Taste B: Boost an/aus
- /fpsboost, /fpsboost on, /fpsboost off, /fpsboost fps (FPS-Anzeige)
- Einstellungen: config/redboost.json
- Fuer den echten Maximal-Boost zusaetzlich: Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling
