# Food art refresh

All 37 shipped PNG textures are 16×16. The inventory set contains 20 supplied meat sprites
and 13 newly generated ingredients, marinades, and dishes. Four new opaque atlases texture
the placeable feasts. No previous placeholder texture remains.

Validation on 2026-09-08: the full Java compilation, `runData`, and `build`/`reobfJar` passed
against Forge 47.2.20, Lycanites Mobs 0.0.9-alpha, and Farmer's Delight 1.3.2. The asset checker
passed 37 textures and 53 models; the recipe/tag checker passed 122 files and 109 item IDs.
Four validator regression tests passed. The JAR contains all 242 source resources unchanged.
Parchment's remote repository timed out, so verification used a local mirror of already-cached
Parchment files through an ignored Gradle init script. No gameplay session was run.

![Inventory textures](food-textures.png)

## Supplied artwork

The project owner's `Downloads/meats/lycanite delight` folder supplied ten raw/cooked pairs.
These files were copied without re-encoding. [meat-texture-map.json](meat-texture-map.json)
records source filenames, destination paths, and SHA-256 hashes.

The supplied `aspite_cutlet`, `concepate_segment`, and `krake_meat` names map to the mod's
existing `aspid_cutlet`, `concapede_segment`, and `krake_steak` IDs. Raw cuts retain their
original registry IDs; the cooked counterparts use `cooked_` prefixes and have matching
smelting, smoking, and campfire recipes.

## New artwork

The built-in `image_gen` tool generated each of the other 17 assets individually, using an
enlarged contact sheet of the supplied sprites as the style reference. The complete final
prompt set is in [generation-prompts.json](generation-prompts.json).

Generated images were sampled to exactly 16×16 without smoothing and mapped to a shared
earthy palette: warm brown bowls, cream bone and crust, amber glaze, sage herbs, and teal/plum
seafood. Item alpha is binary. The generator's neutral checkerboard background was removed
where it returned RGB instead of transparency. Supplied meat sprites bypassed this processing.
The final small PNGs in `src/main/resources/assets/lycanitesdelight/textures/` are the production
assets; the large generation outputs are not shipped in the mod.

## Feast models

![Feast serving states](feast-preview.png)

Each feast has four serving models with actual disappearing portions, a low serving tray,
and distinct food geometry. The default inventory model uses the complete four-serving feast.
`FeastGeometry.java` is the shared source for geometry, UVs, datagen, and hitboxes. Narrow
faces use cropped atlas strips to keep rims, bones, and pastry lattice from looking noisy.

The fixed atlas layout uses Minecraft UV coordinates:

| Region | UV rectangle | Material |
|---|---|---|
| Upper left | 0, 0 → 8, 8 | Food top |
| Upper right | 8, 0 → 16, 8 | Food sides |
| Lower left | 0, 8 → 8, 16 | Serving tray |
| Lower right, upper half | 8, 8 → 16, 12 | Bone / crust |
| Lower right, lower half | 8, 12 → 16, 16 | Garnish |

The preview renders the actual shipped JSON and PNG files with a CPU depth buffer and nearest
texel sampling. It is an asset inspection render, not an in-game screenshot.

## Rechecking the assets

```text
python tools/validate_assets.py
python tools/check_feast_assets.py
python tools/validate_recipe_ids.py
python tools/preview_textures.py
python tools/render_feasts.py
```

The two preview scripts need Pillow; the feast renderer also needs NumPy. Asset validation
uses only Python's standard library. Recipe validation uses the pinned dependency jars in
`localdeps/` or the upstream source checkouts described in the project README.

Full `gradlew runData` regenerates all models, states, recipes, language, and tags. For geometry
work without Forge dependencies, `tools/GenerateFeastAssets.java` can regenerate the 28 feast
resources from the same shared source. `python tools/check_feast_assets.py` compiles that
generator with Java 17, generates expected assets in a temporary build directory, and compares
parsed JSON values against committed output. It accepts Forge's formatting and key order and
leaves shipped resources unchanged.
