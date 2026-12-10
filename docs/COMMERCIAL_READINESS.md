# Commercial readiness (0.1.8)

Development APKs remain available for testing. The current editorial catalogue is demo-only (205 Spanish entries, 20 photographic resources in debug). A commercial Android App Bundle must not be produced with this catalogue.

The new inventory gate checks the existing master baseline: at least 300 reviewed entries in Spanish and English, 300 paired IDs, all 16 categories in both languages and review metadata. It does not certify the quality of reviews, correctness of medical advice, rights, translations, runtime, signing or Play compliance. Those remain independent approval requirements.

- Report: `python3 tools/release_readiness.py`
- Enforce: `python3 tools/release_readiness.py --require-ready`
- Unit tests: `python3 -m unittest discover -s tools -p 'test_release_readiness.py'`
- `bundleRelease` requires the editorial gate. Debug builds and unsigned release APK diagnostics remain available.
- Do not approve entries or populate reviewer fields without actual qualified review.
- Before a commercial upload: complete physical-device tests, privacy/permissions audit, rights and editorial review, signing and Play requirements; obtain product approval.

Repository visibility was changed to public by the owner on 2026-12-10 to restore standard hosted Actions capacity. This supersedes the earlier private-repository decision for Survival Atlas only. Do not commit credentials, private data or signing keys. No change to Windows-Cloud-Lab. A complete historical security audit is still pending.
