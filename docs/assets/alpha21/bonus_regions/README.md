# ALPHA21 — Bonus regions graphics

Graphics-only overlay. No Java, terrain registration, gameplay, music, version or save changes.

10 creature sheets (9 new/modified, 1 exact copy of ALPHA19 snail), 2 full terrain atlases, 5 surface strips, 2 effects, 3 buff icons in two sizes, 2 unlock icons.

Original SPD source: rat, skeleton, slime, sewers and halls atlases from the supplied APD ALPHA16 source; derivative graphics retain original attribution and licensing (see project license and credits). Gnoll silhouette uses the original gnoll as visual reference and original skeleton animations. Snail is from APD ALPHA19. Other bases are authored pixel matrices.

Matrix format: indexed RGBA hex palette (00 alpha transparent), row-major pixels. Frame order in frames.json. `python export_matrices.py` regenerates the PNG assets (Pillow). Each frame is 16×16 except buff icons (8×8 and 16×16). Atlas dimensions 256×512; existing tile indices and alpha layout retained. New surfaces are independent strips, not water registrations.

Preliminary art choices: brown sewage slime, pale green leukocyte, purple nuclei, red disc-shaped blood cell, three linked ATP nodes, green spiked virus. Organic atlas is a recolour of halls plus floor veins, not a new engine tileset layout.

Checked 296,128 pixel positions against exported PNGs, frame bounds, archive CRC. No in-game testing.
