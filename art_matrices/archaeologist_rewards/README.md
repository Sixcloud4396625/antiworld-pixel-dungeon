# Archaeologist reward sprites

Four authored 16×16 item matrices for the Ancient Branch rewards.

| Atlas cell | Item | Reward event |
|---:|---|---|
| 2032 | Holy Punisher Sword | Sleeping Vampire |
| 2033 | Throat Spray | Ancient Chimera |
| 2034 | Salt | Great Autominer |
| 2035 | Waltz Crown | Betrayer |

`build_assets.py` validates every matrix, replaces only these four 16×16 cells
in `core/src/main/assets/sprites/items.png`, and produces `preview.png`.
