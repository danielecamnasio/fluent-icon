"""Verify the alphabetical catalog and edition-specific Activity tools."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=30)

def hierarchy():
    adb("shell", "uiautomator", "dump", "/sdcard/fluent-smoke.xml")
    return ET.fromstring(adb("shell", "cat", "/sdcard/fluent-smoke.xml"))

def find(predicate, timeout=30):
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        try:
            for node in hierarchy().iter("node"):
                if predicate(node.get("text", "")):
                    return node
        except (ET.ParseError, subprocess.SubprocessError):
            pass
        time.sleep(1)
    raise AssertionError("Expected UI element or status not found")

try:
    adb("install", "-r", sys.argv[1])
    adb("logcat", "-c")
    launch = adb("shell", "am", "start", "-W", "-n",
                 "it.fluenticons.pack/.MainActivity")
    print(launch)
    assert "Status: ok" in launch, launch
    find(lambda text: text == "Catalogo icone")
    find(lambda text: text == "A")
    find(lambda text: text == "Authenticator")
    if len(sys.argv) > 2 and sys.argv[2] == "main":
        texts = {node.get("text", "") for node in hierarchy().iter("node")}
        assert "Copia Activity installate" not in texts
        assert "Mostra elenco" not in texts
        assert "Richiedi nuove icone" not in texts
        print("Public edition: alphabetized catalog, no Activity controls")
    else:
        find(lambda text: text == "Richiedi nuove icone")
        button = find(lambda text: text == "Copia Activity installate")
        coords = list(map(int, re.findall(r"\d+", button.get("bounds", ""))))
        assert len(coords) == 4, coords
        adb("shell", "input", "tap", str((coords[0] + coords[2]) // 2),
            str((coords[1] + coords[3]) // 2))
        copied = find(lambda text: bool(re.fullmatch(r"[1-9]\d* Activity copiate negli appunti\.", text)))
        print(copied.get("text"))
finally:
    print(adb("logcat", "-d", "-s", "FluentIcons", "AndroidRuntime"))
