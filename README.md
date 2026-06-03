# Connection Packet Fixer

Relaxes packet limits and timeouts for modded connections.

## What it does

- Raises common login, compression, chunk, and NBT packet limits.
- Extends login, read, and keepalive timeouts.
- Bounds slow disconnect cleanup so closed channels do not hang forever.
- Blocks repeated malformed pre-login traffic.
- Can suppress client disconnects from signed chat verification failures.

## Config

The config is written to `config/connectionpacketfixer.json`.

## Build

```powershell
.\gradlew.bat build
```

Jars are in `fabric/build/libs`, `forge/build/libs`, and `neoforge/build/libs`.

## Credits

- Alchemyyy
- Discord: https://discord.gg/3TCfgHx7gv
