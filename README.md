# Wisp SMP

Paper plugin (`WispSMPCore`) and resource pack (`WispSMPResourcePack`) for the Wisp SMP.

- Server: Paper 1.21.x, Java 21
- Resource pack: `pack_format` 46 (Minecraft 1.21.4)

## Build

```bash
cd WispSMPCore
mvn clean package
```

The jar is written to `WispSMPCore/target/`. Drop it in your server's `plugins/` folder.

Every push builds automatically via GitHub Actions. Download the jar and zipped
resource pack from the **Actions** tab (run -> Artifacts).

## Releases

Push a tag to publish a GitHub Release with the jar and resource pack attached:

```bash
git tag v10.0.0
git push origin v10.0.0
```

## Resource pack

Zip the *contents* of `WispSMPResourcePack/` (so `pack.mcmeta` is at the zip root),
host it, and set `resource-pack` / `resource-pack-sha1` in `server.properties`.
The lives HUD glyphs in `config.yml` (`\uE001`-`\uE007`) depend on this pack.

## Commands

| Command | Description |
|---|---|
| `/wisp <give\|lives\|color\|pedestal\|port\|book\|reload>` | Admin/utility (`wispsmp.admin`) |
| `/twins <link\|unlink> [player]` | Conjoined Twins |
| `/restrictorgui` | Manage Restrictor targets (hold a bound Restrictor) |
