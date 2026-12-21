from pathlib import Path
import re
import xml.etree.ElementTree as ET
import zipfile

version = ET.parse("pom.xml").findtext("{*}version")
if not re.fullmatch(r"\d+\.\d+\.\d+", version):
    raise SystemExit("Invalid release version")
jar = Path("target/PunishGUI.jar")
with zipfile.ZipFile(jar) as archive:
    names = archive.namelist()
    if len(names) != len(set(names)) or archive.testzip():
        raise SystemExit("Duplicate or corrupt entries in the release JAR")
    descriptor = archive.read("plugin.yml").decode().splitlines()
    if f"version: '{version}'" not in descriptor or "api-version: '1.13'" not in descriptor:
        raise SystemExit("Unexpected plugin.yml version or API")
    prefix = "net/bghddevelopment/punishmentgui/"
    required = {"settings.yml", "language.yml", prefix + "PunishGUI.class",
                prefix + "libs/acf/BukkitCommandManager.class", prefix + "libs/xseries/XMaterial.class",
                prefix + "libs/xseries/profiles/ProfilesCore.class"}
    missing = required.difference(names)
    if missing:
        raise SystemExit(f"Missing entries {missing}")
    classes = [name for name in names if name.endswith(".class")]
    for name in classes:
        if name.startswith(("org/bukkit/", "me/clip/", "ca/tweetzy/", "me/arcaniax/",
                            "com/mojang/", "com/cryptomorin/", "co/aikar/commands/", "org/junit/", "org/mockito/")):
            raise SystemExit(f"Unexpected dependency {name}")
        if int.from_bytes(archive.read(name)[6:8], "big") > 52:
            raise SystemExit(f"Bytecode newer than Java 8 in {name}")
print(f"Verified PunishGUI {version} with {len(classes)} Java 8 compatible class files")
