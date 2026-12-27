"""Check the final package, plus resources on both locales."""
import subprocess
import sys
from pathlib import Path
from xml.etree import ElementTree as ET
from zipfile import ZipFile

tool, apk = sys.argv[1:]
def dump(kind):
    return subprocess.check_output([tool, "dump", kind, apk], text=True)

manifest = ET.parse("AndroidManifest.xml")
attr = "{http://schemas.android.com/apk/res/android}"
package = manifest.getroot().get("package")
assert package == "io.github.taszellin.assistkey"
assert "uses-permission" not in dump("permissions")
assert "launchable-activity: name='" + package + ".MainActivity'" in dump("badging")
services = manifest.findall("./application/service")
assert len(services) == 1
assert services[0].get(attr + "permission") == "android.permission.BIND_QUICK_SETTINGS_TILE"
assert services[0].find("intent-filter/action").get(attr + "name") == "android.service.quicksettings.action.QS_TILE"
guide = ET.parse("res/xml/shortcuts.xml").find("shortcut/intent")
assert guide.get(attr + "targetClass") == package + ".GuideActivity"
assert manifest.find("./application/activity[@" + attr + "name='.GuideActivity']") is not None
def strings(folder):
    return {el.get("name") for el in ET.parse(Path("res", folder, "strings.xml")).getroot()
            if el.get("translatable") != "false"}
assert strings("values") == strings("values-zh")
with ZipFile(apk) as z:
    assert z.testzip() is None
    assert {"classes.dex", "AndroidManifest.xml", "resources.arsc"} <= set(z.namelist())
    assert not any(i.endswith((".p12", ".jks", ".pem", ".key")) for i in z.namelist())
print("Package, permission, entry point and translation checks passed.")
