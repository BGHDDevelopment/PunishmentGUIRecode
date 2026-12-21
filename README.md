# PunishmentGUI

PunishmentGUI provides configurable inventory menus for staff commands. The punishment plugin installed on the server handles the configured commands.

## Minecraft 1.8–26.4.1

Install one copy of the release JAR in the server's plugins directory and restart. The plugin targets Java 8. Use the Java version required by your server, including Java 25 for 26.x. PlaceholderAPI, HeadDatabase and Skulls are optional and need versions compatible with the server.

- Use `/punish <target>` or `/punishment <target>` with `punish.use`.
- Use `/punishreload` or `/reloadpunish` with `punish.admin`. A failed reload leaves the previous menus and language active.
- [Changes in 1.1.14](docs/releases/1.1.14.txt)

## Upgrading existing configurations

Keep your `settings.yml` and `language.yml`. Missing language keys use built-in defaults. The plugin reads existing files without rewriting them.

New installations use slot 7 for IP Mute and slot 8 for IP Ban. Existing slots are never reassigned. If your settings place both actions in slot 7, assign one to an unused slot. A duplicate slot is disabled with a warning on startup. Reloading a conflicting layout keeps the last working menu.

Legacy materials, inline variants such as `WOOL:14`, separate `durability` values and numeric `customModelData` remain usable. In menu items and commands, `{player}` and `{target}` mean the selected player. In staff messages, `{player}` remains the recipient. In commands, `{executor}` uses the staff account name to avoid injecting nicknames or formatting. Display text uses the staff display name.

## Building the release

Use Maven 3.9+ with JDK 25. Run both builds in this order so the final JAR uses the Spigot 1.20.6 baseline.

```sh
mvn -B -ntp -Pspigot-26.4.1 clean verify
mvn -B -ntp clean verify
python3 scripts/verify-release.py
```

Distribute `target/PunishGUI.jar`. Maven shades and relocates XSeries and ACF. The original unshaded artifact lacks these dependencies. The master branch workflow creates or refreshes a draft and preserves edited release notes.

**Issue Reporting/Support**

While you may report issues via the "Issues" tab I recommend putting them on our [Discord](https://bghddevelopment.com/discord) as it will be a faster response.

**Suggestions**

We do have a suggestions and feedback site [here](https://feedback.bghddevelopment.com) which is reviewed by project maintainers, but feel free to make a pull request to add cool features without posting there!

**License**

Please view the [LICENSE](https://github.com/BGHDDevelopment/PunishmentGUIRecode/blob/master/LICENSE) file for more information on the license of this source code. 
