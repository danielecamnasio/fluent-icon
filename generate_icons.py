"""Generate Android icon-pack resources from the root PNG catalog and mapping file."""
import json
from pathlib import Path
import re
import shutil
import struct
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent
BASE = ROOT / "app/src/main"
DRAWABLE = BASE / "res/drawable-nodpi"
NAME = re.compile(r"fluent_[a-z0-9_]+")
COMPONENT = re.compile(r"[A-Za-z0-9_.]+/[A-Za-z0-9_.$]+")

EXCLUSIVE_PACKAGES = {
    "fluent_copilot": ["com.microsoft.copilot"],
    "fluent_edge": ["com.microsoft.emmx"],
    "fluent_onenote": ["com.microsoft.office.onenote"],
    "fluent_xbox": ["com.microsoft.xboxone.smartglass"],
    "fluent_outlook": ["com.microsoft.office.outlook"],
    "fluent_weather": ["com.microsoft.amp.apps.bingweather"],
}

def write_xml(root, paths):
    ET.indent(root, space="  ")
    for path in paths:
        path.parent.mkdir(parents=True, exist_ok=True)
        ET.ElementTree(root).write(path, encoding="utf-8", xml_declaration=True)

def main():
    sources = {p.stem: p for p in sorted(ROOT.glob("fluent_*.png"))}
    if not sources or "fluent_app" not in sources:
        raise ValueError("Missing icon catalog or official app icon")
    for name, path in sources.items():
        data = path.read_bytes()
        if not NAME.fullmatch(name) or data[:16] != b"\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR":
            raise ValueError(f"Invalid Android PNG: {path.name}")
        width, height = struct.unpack(">II", data[16:24])
        expected = 512 if name == "fluent_app" else 192
        if (width, height) != (expected, expected):
            raise ValueError(f"{path.name}: expected {expected}x{expected}, got {width}x{height}")

    def unique_keys(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError(f"Duplicate mapping: {key}")
            result[key] = value
        return result

    mappings = json.loads((ROOT / "icon_mappings.json").read_text(encoding="utf-8"),
                          object_pairs_hook=unique_keys)
    for component, drawable in mappings.items():
        if not COMPONENT.fullmatch(component) or drawable not in sources:
            raise ValueError(f"Invalid mapping: {component} -> {drawable}")
        if drawable == "fluent_app":
            raise ValueError("The pack logo is reserved for the application manifest")
        allowed = EXCLUSIVE_PACKAGES.get(drawable)
        if allowed and component.split("/", 1)[0] not in allowed:
            raise ValueError(f"Icon reserved for its own app: {component} -> {drawable}")

    DRAWABLE.mkdir(parents=True, exist_ok=True)
    for stale in DRAWABLE.glob("fluent_*.png"):
        if stale.stem not in sources:
            stale.unlink()
    for name, path in sources.items():
        shutil.copyfile(path, DRAWABLE / path.name)

    filters = ET.Element("resources")
    for component, drawable in sorted(mappings.items()):
        ET.SubElement(filters, "item", component=f"ComponentInfo{{{component}}}", drawable=drawable)
    write_xml(filters, (BASE / "assets/appfilter.xml", BASE / "res/xml/appfilter.xml"))

    selectable = sorted(name for name in sources if name != "fluent_app")
    catalog = ET.Element("resources")
    for name in selectable:
        ET.SubElement(catalog, "item", drawable=name)
    write_xml(catalog, (BASE / "assets/drawable.xml", BASE / "res/xml/drawable.xml"))

    resources = ET.Element("resources")
    array = ET.SubElement(resources, "string-array", name="icons")
    for name in selectable:
        ET.SubElement(array, "item").text = name
    write_xml(resources, (BASE / "res/values/icons.xml",))
    print(f"Prepared {len(selectable)} selectable icons, pack logo, and {len(mappings)} component mappings")

if __name__ == "__main__":
    main()
