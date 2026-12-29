import os
import xml.etree.ElementTree as ET
from xml.sax.saxutils import escape

RES_DIR = "/app/applet/app/src/main/res"

def xml_escape_text(val: str) -> str:
    escaped = escape(val, {'"': "&quot;"})
    # Escape apostrophes cleanly for Android strings.xml (avoid double-escaping)
    out = []
    i = 0
    while i < len(escaped):
        ch = escaped[i]
        if ch == "'" and (i == 0 or escaped[i - 1] != "\\"):
            out.append("\\'")
        else:
            out.append(ch)
        i += 1
    return "".join(out)

def apply_translations(locale_dir_suffix: str, translations: dict[str, str], allow_prayer: bool = False):
    path = os.path.join(RES_DIR, f"values-{locale_dir_suffix}", "strings.xml")
    with open(path, "r", encoding="utf-8") as f:
        raw = f.read()

    tree = ET.parse(path)
    existing_keys = {e.attrib["name"] for e in tree.getroot().findall("string")}

    lines = []
    for k, v in translations.items():
        if not allow_prayer and (k.startswith("prayer_") or k.endswith("_with_prayer") or k == "weather_theme_emerald_mosque"):
            continue
        if k in existing_keys:
            continue
        lines.append(f'    <string name="{k}">{xml_escape_text(v)}</string>')

    if not lines:
        print(f"values-{locale_dir_suffix}: already up-to-date")
        return

    closing = "</resources>"
    idx = raw.rfind(closing)
    assert idx != -1, f"Missing </resources> in {path}"
    prefix = raw[:idx].rstrip()
    updated = prefix + "\n" + "\n".join(lines) + "\n</resources>\n"
    with open(path, "w", encoding="utf-8") as f:
        f.write(updated)
    ET.parse(path)  # validate XML
    print(f"values-{locale_dir_suffix}: added {len(lines)} keys")
