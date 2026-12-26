#!/usr/bin/env python3
"""Validate JODO's installed identity and launcher resource wiring without Android tooling."""
from pathlib import Path
from struct import unpack
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "app/src/main"
ANDROID = "{http://schemas.android.com/apk/res/android}"


def png_dimensions(path: Path) -> tuple[int, int]:
    with path.open("rb") as image:
        header = image.read(24)
    if len(header) != 24 or header[:8] != b"\x89PNG\r\n\x1a\n" or header[12:16] != b"IHDR":
        raise ValueError(f"Not a PNG: {path}")
    return unpack(">II", header[16:24])


def main() -> None:
    build = (ROOT / "app/build.gradle.kts").read_text()
    assert re.search(r'applicationId\s*=\s*"com\.crossberry\.jodo"', build)
    assert 'namespace = "dev.patrickgold.florisboard"' in build  # source namespace intentionally retained
    manifest = ET.parse(APP / "AndroidManifest.xml").getroot()
    application = manifest.find("application")
    assert application is not None
    assert application.get(ANDROID + "icon") == "@mipmap/jodo_app_icon"
    assert application.get(ANDROID + "roundIcon") == "@mipmap/jodo_app_icon_round"
    assert application.get(ANDROID + "label") == "@string/floris_app_name"  # compatible resource alias
    assert any(alias.get(ANDROID + "icon") == "@mipmap/jodo_app_icon"
               for alias in application.findall("activity-alias"))
    values = ET.parse(APP / "res/values/strings.xml").getroot()
    assert next(item.text for item in values.findall("string") if item.get("name") == "app_name") == "JODO Keyboard"
    for icon_name in ("jodo_app_icon", "jodo_app_icon_round"):
        adaptive = ET.parse(APP / f"res/mipmap-anydpi-v26/{icon_name}.xml").getroot()
        assert adaptive.find("background").get(ANDROID + "drawable") == "@drawable/jodo_icon_background"
        assert adaptive.find("foreground").get(ANDROID + "drawable") == "@drawable/ic_jodo_adaptive_foreground"
        assert adaptive.find("monochrome").get(ANDROID + "drawable") == "@drawable/ic_app_icon_monochrome"
        for density, size in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96),
                              ("xxhdpi", 144), ("xxxhdpi", 192)):
            assert png_dimensions(APP / f"res/mipmap-{density}/{icon_name}.png") == (size, size)
    assert png_dimensions(APP / "res/drawable-nodpi/ic_jodo_adaptive_foreground.png") == (432, 432)
    assert png_dimensions(ROOT / "fastlane/metadata/android/en-US/images/icon.png") == (512, 512)
    ET.parse(APP / "res/drawable/jodo_icon_background.xml")
    ET.parse(APP / "res/drawable/ic_jodo_notification.xml")
    strings = ET.parse(APP / "res/values/strings_dont_translate.xml").getroot()
    assert next(item.text for item in strings.findall("string") if item.get("name") == "jodo__publisher_url") == "https://crossberry.vercel.app"
    print("JODO branding resources, PNG dimensions and manifest wiring verified")


if __name__ == "__main__":
    main()
