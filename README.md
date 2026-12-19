# Fluent Icons

Android icon pack for Microsoft Launcher (Android 12 or later).

## Branches

- `main`: public edition, catalog only, no Activity collection or clipboard tools.
- `beta`: development edition with Activity preview and copy tools, plus the same alphabetical catalog.

Both editions use the same icon resources, component mappings and Android application ID. They replace each other on a device when signed with the same key. Keep shared icon changes synchronized in both branches.

## Add or replace an icon

- Add a root-level PNG named `fluent_<name>.png`, 192 × 192 pixels, transparent background.
- To replace an icon, keep its existing filename. The official application icon is `fluent_app.png` (512 × 512 pixels).
- Add or update the exact launcher component in `icon_mappings.json` using the form `package/activity` and the drawable name without the extension.
- Run `python3 generate_icons.py`. This validates the PNGs and mappings and regenerates the resource catalog and both copies of the appfilter.
- The GitHub Actions workflow runs the generator and builds the debug APK on pushes to either branch.

If a launcher component is not mapped, its original application icon is left unchanged.
