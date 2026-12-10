# Validation of catalog growth and imported GPX

The consolidated 205-entry candidate f50be8f passed all six checks. The new 208-entry candidate compiled successfully, but its runtime suites were skipped by the earlier branch filter.

This change enables instrumentation for the expanded branch, computes the visual catalog count from the packaged Spanish JSON assets, verifies the three shelter lessons in the Room import test, and runs an existing GPX store/reopen test as a fifth independent emulator job. The GPX fixture is synthetic (3060 points); it checks persistence after force-stop, absence of fabricated precision, round-trip export and refusal to turn an imported track into an active return route. Only the dedicated disposable emulator's app data is cleared before the GPX fixture. No production data is affected.

All runtime results for this revision remain pending. Sources for the three shelter lessons were checked against NPS pages on 10 December 2026; no human review or commercial approval is implied.
