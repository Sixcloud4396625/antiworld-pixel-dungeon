# APD language tools — developer only

The playable build contains no translator or bilingual database. The physical L2 pages are stored in `core/src/main/assets/apd/ancient_documents`; the full simulation data and CLI are outside the shipped asset tree under `tools/languages/data`.

Offline CLI: `python tools/languages/translate.py --help`. Build offline library: `python tools/languages/build_library.py PATH_TO/output_large`. The original history is not regenerated. Java analysis tests use the offline source in `tools/languages/java`. The journal only reads collected pages. The six native books are still initial editions; the semantic-relations index and historical comparison tables are developer data, not completed monolingual definitions.
