# FunRTP

Eigenständiges Paper-Plugin für das FunSMP-Random-Teleport-Menü.

## Build
Voraussetzungen: Java 25 und Maven.

```bash
mvn clean package
```

Die JAR liegt anschließend unter `target/FunRTP-1.0.0.jar`. Paper API ist eine `provided`-Abhängigkeit und muss nicht in die Plugin-JAR gepackt werden.

## Installation
JAR in `plugins/` legen, Server starten und `plugins/FunRTP/config.yml` konfigurieren. Welt-Namen müssen exakt den Bukkit-Weltnamen entsprechen.

## Befehle und Rechte
- `/rtp` – Menü öffnen (`funrtp.use`)
- `funrtp.world.overworld`, `funrtp.world.nether`, `funrtp.world.end`
- `funrtp.bypass.cooldown`
- `funrtp.admin`

Die GUI verwendet ein normales Bukkit-Inventar und ist damit auch mit Geyser-Bedrock-Clients nutzbar. Floodgate ist nicht erforderlich.
