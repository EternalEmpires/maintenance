# Maintenance

Maintenance puts [Eternal Empires](https://eternalempires.net) into a network-wide maintenance mode with a single toggle — kicking connected players (except staff) and blocking new logins until it's turned back off.

## What it does

`/maintenance` toggles the network's maintenance state. Turning it on immediately kicks every online player who doesn't have the bypass permission with a "Server is currently under maintenance" message, and — on the Velocity side — a `PlayerLoginListener` blocks anyone without bypass from connecting at all while maintenance stays enabled. The state itself is stored centrally (`MaintenanceProvider`), so Paper and Velocity always agree on whether maintenance is active.

### Commands

| Command | Description | Permission |
|---|---|---|
| `/maintenance` | Toggle maintenance mode on/off | `eternalempires.maintenance.use` |

Players with `eternalempires.maintenance.bypass` are exempt from both the kick and the login block.

## The API

`MaintenanceProvider.getInstance()` is the entry point: `isMaintenanceEnabled()` to check the current state, `setMaintenance(boolean)` to change it. Any plugin that needs to behave differently during maintenance (pausing scheduled events, for instance) can check this instead of tracking its own flag.

## Modules

- **`api`** — the public `MaintenanceProvider` abstract class. No implementation, published for other plugins to depend on.
- **`common`** — the MongoDB-backed implementation via Morphia, shared between platforms so state stays consistent.
- **`paper`** — the Paper platform module: the `/maintenance` command and player kicking.
- **`velocity`** — the Velocity platform module: blocking logins at the proxy while maintenance is active.

## Requirements

Java 21, a MongoDB instance, and either Paper 1.21+ or Velocity depending on which module you run.

## Building

```bash
./gradlew build
```

To get a plugin jar, build the platform module's shadow jar, e.g.:

```bash
./gradlew paper:shadowJar
```

The resulting jar is written to `paper/build/libs/` (or `velocity/build/libs/`).

## Configuration

On first run, `database.yml` is generated, configuring the MongoDB connection used to store the maintenance state.

## Using the API from another plugin

If your plugin needs to check or react to maintenance state, depend on `maintenance-api`:

```groovy
repositories {
    maven {
        url 'https://packages.eternalempires.net'
    }
}

dependencies {
    compileOnly 'net.eternalempires:maintenance-api:VERSION'
}
```

Replace `VERSION` with the release you want to target — see the [Releases](https://github.com/eternalempires/maintenance/releases) page for available versions.

## License

See [LICENSE](LICENSE).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).
