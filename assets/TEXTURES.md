# Sakura & Jade — Texture Atlas

`atlas.png`: 2048×2048 PNG, 4×4 grid of 512×512 tiles, index 0–15 row-major
(col = index % 4, row = index // 4; tile pixel origin = (col×512, row×512), top-left origin).
Tiles 0–13: Poly Haven 1k diffuse JPGs (1024×1024), resized to 512×512 (Lanczos, mild sharpen).
Tiles 14–15: procedural alpha foliage generated with PIL (seeded ellipse clusters, binary alpha —
opaque leaf/petal pixels, fully transparent background; use alpha-test or alpha-blend).
Whole atlas quantized to a 256-colour palette with libimagequant (pngquant engine) to keep size down;
tiles 0–13 remain fully opaque. No second atlas needed — all 16 tiles fit in one atlas.

## Licence

All Poly Haven assets are CC0 (public domain, https://polyhaven.com/license) — free for any use,
attribution not required; sources listed below for provenance. Procedural tiles are original, CC0.

## Tile map

| Index | Name | Original asset | Source URL | Licence |
|---|---|---|---|---|
| 0 | asphalt | asphalt_02 | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/asphalt_02/asphalt_02_diff_1k.jpg | CC0 (Poly Haven) |
| 1 | concrete_pavement | concrete_pavement | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/concrete_pavement/concrete_pavement_diff_1k.jpg | CC0 (Poly Haven) |
| 2 | plaster_wall | plastered_wall | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/plastered_wall/plastered_wall_diff_1k.jpg | CC0 (Poly Haven) |
| 3 | brick | brick_wall_02 | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/brick_wall_02/brick_wall_02_diff_1k.jpg | CC0 (Poly Haven) |
| 4 | wood_planks | wood_planks | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/wood_planks/wood_planks_diff_1k.jpg | CC0 (Poly Haven) |
| 5 | roof_tiles | grey_roof_tiles | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/grey_roof_tiles/grey_roof_tiles_diff_1k.jpg | CC0 (Poly Haven) |
| 6 | stone_wall | japanese_stone_wall | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/japanese_stone_wall/japanese_stone_wall_diff_1k.jpg | CC0 (Poly Haven) |
| 7 | grass | leafy_grass | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/leafy_grass/leafy_grass_diff_1k.jpg | CC0 (Poly Haven) |
| 8 | sand | sand_01 | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/sand_01/sand_01_diff_1k.jpg | CC0 (Poly Haven) |
| 9 | dirt_ground | park_dirt | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/park_dirt/park_dirt_diff_1k.jpg | CC0 (Poly Haven) |
| 10 | metal | metal_plate | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/metal_plate/metal_plate_diff_1k.jpg | CC0 (Poly Haven) |
| 11 | tatami | tatami_mat | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/tatami_mat/tatami_mat_diff_1k.jpg | CC0 (Poly Haven) |
| 12 | marble | marble_01 | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/marble_01/marble_01_diff_1k.jpg | CC0 (Poly Haven) |
| 13 | corrugated_metal | corrugated_iron_02 | https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/corrugated_iron_02/corrugated_iron_02_diff_1k.jpg | CC0 (Poly Haven) |
| 14 | foliage_green (leaf cluster, alpha) | procedural (PIL, seed 42) | — | CC0 (original) |
| 15 | cherry_blossom (pink cluster, alpha) | procedural (PIL, seed 77) | — | CC0 (original) |

## Notes

- Every source URL verified with `curl -I` (HTTP 200) before download; downloaded sizes matched the Poly Haven API.
- Substitutions after visual check: asphalt uses `asphalt_02` (visible grain/cracks) instead of plain `asphalt_01`;
  marble uses `marble_01` (large stone tiles) instead of mosaic-like `marble_tiles`;
  corrugated metal uses `corrugated_iron_02` (clear dark corrugation) instead of pale, flat-looking `corrugated_iron`.
- `grey_roof_tiles` and `japanese_stone_wall` chosen to fit the Japan/China setting; `tatami_mat` for interiors.
- Inset UVs slightly (e.g. half-texel) when sampling tiles to avoid bleeding between neighbouring tiles,
  especially with mipmaps.
