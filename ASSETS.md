# Sakura & Jade v3.0.0 — Asset Packs

All Poly Haven assets are **CC0** (https://polyhaven.com/license). Procedural textures and all audio are original, generated for Sakura & Jade (no samples).

## Packs

- **sakura-assets-tex.zip** — 697.4 MB (697,413,912 bytes), 78 files, uncompressed 714.9 MB (714,863,399 bytes)
  - sha256: `fd572ddbec84a65a904aac50743b96277164855618f2448cea3eb0b45dd1d21a`
- **sakura-assets-models.zip** — 1081.0 MB (1,081,027,373 bytes), 171 files, uncompressed 2086.9 MB (2,086,918,413 bytes)
  - sha256: `7b38b2ac68986d3b067d0863f4c16d673e1a806fd9dcd42917744d230be1067f`
- **sakura-assets-audio.zip** — 18.0 MB (17,956,015 bytes), 10 files, uncompressed 18.0 MB (17,988,787 bytes)
  - sha256: `752a862ea0cb38e989d73d7e8e69976f13eaac0d50e98893531cce8f5dbe8676`

**Total:** 1796.4 MB (1,796,397,300 bytes) zipped, 2819.8 MB (2,819,770,599 bytes) installed.

## Substitutions

- None. Every requested Poly Haven ID existed and was used as specified.

Sky choices: day = `kloppenheim_06_puresky`, dusk = `belfast_sunset_puresky` (sunset puresky), night = `moonless_golf`, all 4K HDR. The `sky_*.jpg` files are 4096×2048 equirectangular tonemapped versions converted from those HDRs (Radiance HDR decoded in Python, Reinhard tonemap, gamma 2.2; per-file exposure in manifest.json).

## Textures (`sakura-assets-tex.zip`, 4K JPG diff/nor_gl/rough unless noted)

| # | Name | Source | Files |
|---|---|---|---|
| 0 | asphalt | Poly Haven `asphalt_02` | `tex/0_asphalt_diff.jpg`, `tex/0_asphalt_nor.jpg`, `tex/0_asphalt_rough.jpg` |
| 1 | concrete | Poly Haven `concrete_pavement` | `tex/1_concrete_diff.jpg`, `tex/1_concrete_nor.jpg`, `tex/1_concrete_rough.jpg` |
| 2 | plaster | Poly Haven `plastered_wall` | `tex/2_plaster_diff.jpg`, `tex/2_plaster_nor.jpg`, `tex/2_plaster_rough.jpg` |
| 3 | brick | Poly Haven `brick_wall_02` | `tex/3_brick_diff.jpg`, `tex/3_brick_nor.jpg`, `tex/3_brick_rough.jpg` |
| 4 | wood | Poly Haven `wood_planks` | `tex/4_wood_diff.jpg`, `tex/4_wood_nor.jpg`, `tex/4_wood_rough.jpg` |
| 5 | roof | Poly Haven `grey_roof_tiles` | `tex/5_roof_diff.jpg`, `tex/5_roof_nor.jpg`, `tex/5_roof_rough.jpg` |
| 6 | stone | Poly Haven `japanese_stone_wall` | `tex/6_stone_diff.jpg`, `tex/6_stone_nor.jpg`, `tex/6_stone_rough.jpg` |
| 7 | grass | Poly Haven `leafy_grass` | `tex/7_grass_diff.jpg`, `tex/7_grass_nor.jpg`, `tex/7_grass_rough.jpg` |
| 8 | sand | Poly Haven `sand_01` | `tex/8_sand_diff.jpg`, `tex/8_sand_nor.jpg`, `tex/8_sand_rough.jpg` |
| 9 | dirt | Poly Haven `park_dirt` | `tex/9_dirt_diff.jpg`, `tex/9_dirt_nor.jpg`, `tex/9_dirt_rough.jpg` |
| 10 | metal | Poly Haven `metal_plate` | `tex/10_metal_diff.jpg`, `tex/10_metal_nor.jpg`, `tex/10_metal_rough.jpg` |
| 11 | tatami | Poly Haven `tatami_mat` | `tex/11_tatami_diff.jpg`, `tex/11_tatami_nor.jpg`, `tex/11_tatami_rough.jpg` |
| 12 | marble | Poly Haven `marble_01` | `tex/12_marble_diff.jpg`, `tex/12_marble_nor.jpg`, `tex/12_marble_rough.jpg` |
| 13 | corrugated | Poly Haven `corrugated_iron_02` | `tex/13_corrugated_diff.jpg`, `tex/13_corrugated_nor.jpg`, `tex/13_corrugated_rough.jpg` |
| 14 | foliage | Procedural original | `tex/14_foliage_diff.png`, `tex/14_foliage_nor.jpg`, `tex/14_foliage_rough.jpg` |
| 15 | cherry | Procedural original | `tex/15_cherry_diff.png`, `tex/15_cherry_nor.jpg`, `tex/15_cherry_rough.jpg` |
| 16 | cobble | Poly Haven `cobblestone_01` | `tex/16_cobble_diff.jpg`, `tex/16_cobble_nor.jpg`, `tex/16_cobble_rough.jpg` |
| 17 | rock | Poly Haven `cliff_side` | `tex/17_rock_diff.jpg`, `tex/17_rock_nor.jpg`, `tex/17_rock_rough.jpg` |
| 18 | snow | Poly Haven `snow_02` | `tex/18_snow_diff.jpg`, `tex/18_snow_nor.jpg`, `tex/18_snow_rough.jpg` |
| 19 | gravel | Poly Haven `gravel_ground_01` | `tex/19_gravel_diff.jpg`, `tex/19_gravel_nor.jpg`, `tex/19_gravel_rough.jpg` |
| 20 | woodfloor | Poly Haven `wood_floor` | `tex/20_woodfloor_diff.jpg`, `tex/20_woodfloor_nor.jpg`, `tex/20_woodfloor_rough.jpg` |
| 21 | bamboo | Poly Haven `bamboo_wall_02` | `tex/21_bamboo_diff.jpg`, `tex/21_bamboo_nor.jpg`, `tex/21_bamboo_rough.jpg` |
| 22 | concretewall | Poly Haven `concrete_wall_001` | `tex/22_concretewall_diff.jpg`, `tex/22_concretewall_nor.jpg`, `tex/22_concretewall_rough.jpg` |
| 23 | shoji | Procedural original | `tex/23_shoji_diff.jpg`, `tex/23_shoji_nor.jpg`, `tex/23_shoji_rough.jpg` |

Foliage (14) and cherry (15) diffuse maps are 2048×2048 alpha PNGs with real cutout (radial density falloff, gaps between leaf/blossom clusters, no square silhouette): foliage 54.6% fully transparent pixels, cherry 53.1% fully transparent, with generated normal/roughness JPGs. Shoji (23) is a procedural 2048 warm-paper + dark-wood lattice with generated normal/roughness.

## Sky

- day: Poly Haven `kloppenheim_06_puresky` — `sky/kloppenheim_06_puresky_4k.hdr`, `sky/sky_day.jpg`
- dusk: Poly Haven `belfast_sunset_puresky` — `sky/belfast_sunset_puresky_4k.hdr`, `sky/sky_dusk.jpg`
- night: Poly Haven `moonless_golf` — `sky/moonless_golf_4k.hdr`, `sky/sky_night.jpg`

## Models (`sakura-assets-models.zip`, Poly Haven glTF, 2K textures)

| Model | Size | Triangles | Files |
|---|---|---|---|
| pine_tree_01 | 982.1 MB | 17,182,252 | 14 |
| fir_tree_01 | 510.2 MB | 6,982,937 | 14 |
| island_tree_01 | 79.8 MB | 1,599,403 | 11 |
| jacaranda_tree | 229.6 MB | 3,863,832 | 11 |
| tree_small_02 | 115.3 MB | 2,062,487 | 11 |
| street_lamp_01 | 5.9 MB | 30,610 | 5 |
| street_lamp_02 | 5.1 MB | 20,338 | 5 |
| painted_wooden_bench | 8.0 MB | 630 | 5 |
| coast_rocks_01 | 28.6 MB | 679,936 | 5 |
| rock_moss_set_01 | 3.3 MB | 63,127 | 5 |
| grass_medium_01 | 8.0 MB | 24,730 | 5 |
| flower_gazania | 7.5 MB | 14,340 | 5 |
| chinese_armchair | 5.9 MB | 2,675 | 5 |
| chinese_tea_table | 6.0 MB | 2,508 | 5 |
| wooden_lantern_01 | 14.0 MB | 8,321 | 8 |
| korean_public_payphone_01 | 6.5 MB | 48,132 | 5 |
| fire_hydrant | 14.7 MB | 86,316 | 8 |
| metal_trash_can | 17.5 MB | 13,960 | 8 |
| wooden_crate_01 | 8.3 MB | 6,576 | 5 |
| wine_barrel_01 | 2.2 MB | 10,820 | 5 |
| planter_box_01 | 8.0 MB | 8,094 | 5 |
| outdoor_table_chair_set_01 | 3.2 MB | 9,828 | 8 |
| covered_car | 8.1 MB | 12,592 | 5 |
| potted_plant_01 | 9.0 MB | 176,226 | 8 |

Models total: 2086.9 MB (2,086,918,413 bytes), 32,910,670 triangles. Each model is under `models/<id>/` with its `.gltf`, `.bin` and textures at their original relative paths.

## Audio (`sakura-assets-audio.zip`, procedural original, stereo 44.1 kHz OGG Vorbis, 90 s seamless loops)

- `audio/birds_dawn.ogg` (1.76 MB) — Layered synthesized dawn birdsong chirps over soft morning air
- `audio/sea_shore.ogg` (1.74 MB) — Filtered-noise surf swells (~9s period) with foam hiss
- `audio/rain_roof.ogg` (1.76 MB) — Broadband rain noise, roof patter droplets and occasional drips
- `audio/city_street.ogg` (1.62 MB) — Low traffic rumble, passing-vehicle whooshes, distant horns, sparse birds
- `audio/train_ride.ogg` (1.64 MB) — Rhythmic rail-joint thumps, carriage rumble, two distant horn blasts, faint rail squeal
- `audio/cafe_room.ogg` (1.67 MB) — Murmuring room tone, cup/cutlery clinks, sparse soft original piano notes
- `audio/night_crickets.ogg` (2.78 MB) — Nine pulsed synthesized cricket voices, soft night air, occasional owl hoots
- `audio/river_stream.ogg` (1.67 MB) — Babbling filtered noise with synthesized bubble chirps and splashes
- `audio/wind_mountain.ogg` (1.64 MB) — Slow gusting low wind noise with faint whistling and distant birds
- `audio/harbour_gulls.ogg` (1.72 MB) — Synthesized gull cries over harbour water laps, buoy bell, distant foghorn

Full source URLs, per-file sizes and hashes are in `manifest.json`.
