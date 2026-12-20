### Notes
- ALWAYS USE MINECRAFT'S CLASSES WHEN AND AS MUCH POSSIBLE SO OPTIMIZATION MODS CAN TAKE THE WHEEL AFTER
- Keep TODO updated
- Bump mod version for every code change for every commit (In `stonecutter.properties.toml` and `CoreLibs.java`)
- A lot of classes such as utils etc. can be copied from JustMili's other projects

# FIRST-PRIORITY TODO (EARLY BETA)
- [APPELS, WIP] Add full TOML support (including for old file conversion) to the config library
  - NOTE: Appels, please move ttomle to `v1.common`
- [EVERYONE] Finish all the events
- [MILLIE, VIVI] Finish reworking data generation utils
- [EVERYONE] Adapt all code with stonecutter to run on all versions
  - Additionally exclude some files from being included in some jars at all

# TODO (EARLY BETA)
- [MILLIE] Implement/intergrate BluSpring's DataFixerAPI when told it's done
- [MILLIE, WIP] Rework most util classes, attempt optimizations, add a bit more functionality to all
- [EVERYONE, WIP] Write Javadocs, KDocs and comments to better document the code
- [POLLO] ADD AN ICON

# TODO (RELEASE ALPHA)
- [APPELS] Add Terrain Adapter util (read comment in `v1.lib.util.common.TerrainAdapter`)
- Add a Screen lib for easy screen creation 
  - Easy enabling/disabling and adding screen elements
  - Similar builder layout to Config Lib
- [REQUIRES CONFIG AND SCREEN LIB FINISHED] Add a proper config screen for Core Libs for our config

# TODO (RELEASE BETA)
- Add own version of terrablender because fuck you I want fewer dependencies

# TODO (FULL RELEASE)
- Create `docs.lumynitystudios.net` for proper documentation