## Unofficial Paper 26.4.1 compatibility port (5.3.5-1)

Modified by pc1412 on 2027-01-01, based on the upstream OpenInv 5.3.5 tag.
The original GPL-3.0 license, author names and existing adapters are retained.
This fork adds a dedicated Paper 26.4.1 adapter (build 94): the new slot section
parameter, the tooltip display constructor, and exact-version selection.
Spigot 26.4.1 and Folia 26.4.1 are not validated by this port.

Download the fork release from [pc1412/OpenInv](https://github.com/pc1412/OpenInv/releases).
The source includes the Gradle module. The release is produced using
`scripts/build-paper-26.4.1-port.py`, which compiles the changed Java classes
against a prepared Paper server and merges them with the SHA-256-verified
upstream release JAR. A full Gradle build was not used for this release.
Use JDK 25 and Python 3:

```sh
python3 scripts/build-paper-26.4.1-port.py OpenInv-5.3.5.jar /path/to/paper-server OpenInv-5.3.5-1.jar
```

## About

OpenInv is a Bukkit plugin which allows users to open and edit anyone's
inventory or ender chest - online or not!

Downloads are available on [GitHub](https://github.com/Jikoo/OpenInv/releases), [DBO](https://dev.bukkit.org/projects/openinv)/[CurseForge](https://www.curseforge.com/minecraft/bukkit-plugins/openinv), [Modrinth](https://modrinth.com/plugin/openinv), and [Hangar](https://hangar.papermc.io/jikoo/OpenInv).

## Features

- **OpenInv**: Open anyone's inventory, even if they're offline.
  - Read-only mode! Don't grant edit permission.
  - Cross-world support! Allow access only from the same world.
  - No duplicate slots! Only armor is accessible when opening self (if allowed at all)!
  - Drop items as the player! Place items in the dropper slot in the bottom right. Can be disabled via permission!
  - Allow any item in armor slots! Configurable via permission.
- **OpenEnder**: Open anyone's ender chest, even if they're offline.
  - Allow access only to own ender chest! Don't grant permission to open others.
  - Read-only mode! Don't grant edit permission.
  - Cross-world support! Allow access only from the same world.
- **SilentContainer**: Open containers without displaying an animation or making sound.
- **AnyContainer**: Open containers, even if blocked by ocelots or blocks.
- **Resource Pack Support**: Personalize view using resource pack tricks like custom fonts and characters. See [the wiki](https://github.com/Jikoo/OpenInv/wiki/Customizing-Inventories) for details.

## Commands

See [the wiki](https://github.com/Jikoo/OpenInv/wiki/Commands).

## Permissions

See [the wiki](https://github.com/Jikoo/OpenInv/wiki/Permissions)

## For Developers

### As a Dependency

The OpenInv API is available via [JitPack](https://jitpack.io/).

```xml
  <repositories>
    <repository>
      <id>jitpack.io</id>
      <url>https://jitpack.io</url>
    </repository>
  </repositories>
```

```xml
  <dependencies>
    <dependency>
      <groupId>com.github.Jikoo</groupId>
      <artifactId>OpenInv</artifactId>
      <version>${openinv.version}</version>
    </dependency>
  </dependencies>
```

Note that since JitPack only builds the API now, the "full" OpenInv jar on JitPack is actually the openinvapi artifact.
This is a change from previous dependency declaration that I hope to revert.

### Compilation

Execute the gradle wrapper:  
`./gradlew build`

If you encounter issues with building the Spigot module, try running BuildTools manually.
