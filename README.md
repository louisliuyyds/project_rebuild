# Mietwagen-System (Car Rental System)

Ein auf Java Swing und PostgreSQL basierendes Mietwagen-Verwaltungssystem mit Unterstützung für Benutzeranmeldung, Fahrzeugreservierung, Mitarbeiterverwaltung und mehr.

## Technologie-Stack

- **Java 22** - Programmiersprache
- **Gradle** - Build-Tool
- **Swing** - GUI-Framework
- **PostgreSQL** - Datenbank (unter Verwendung von Supabase)
- **jbcrypt** - Passwortverschlüsselung

## Projektstruktur

```
project_rebuild/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── datenbank/     # Datenbank-Zugriffsschicht
│   │   │   ├── service/       # Geschäftslogik-Schicht
│   │   │   ├── ui/            # Benutzeroberfläche
│   │   │   ├── panel/         # Panel-Komponenten
│   │   │   ├── adapter/       # Adapter-Muster
│   │   │   ├── defaults/      # Datenmodelle
│   │   │   └── main/          # Programmeinstieg
│   │   └── resources/
│   │       └── config.properties  # Datenbankkonfiguration (muss erstellt werden)
├── build.gradle
├── config.properties.example
└── README.md
```

## Systemanforderungen

- JDK 22 oder höher
- Gradle 8.0+
- PostgreSQL-Datenbank (oder Supabase)

## Konfiguration

### 1. Projekt klonen

```bash
git clone <repository-url>
cd project_rebuild
```

### 2. Datenbank konfigurieren

Kopieren Sie die Konfigurationsvorlage und füllen Sie die tatsächlich Datenbankinformationen ein:

```bash
cp config.properties.example config.properties
```

Bearbeiten Sie die Datei `config.properties`:

```properties
db.url=jdbc:postgresql://your-host:6543/postgres
db.user=your-username
db.password=your-password
```

**Oder verwenden Sie Umgebungsvariablen (empfohlen für Produktionsumgebungen):**

```bash
export DB_URL=jdbc:postgresql://your-host:6543/postgres
export DB_USER=your-username
export DB_PASSWORD=your-password
```

Umgebungsvariablen haben Vorrang vor der Konfigurationsdatei.

### 3. Abhängigkeiten installieren

```bash
gradle build
```

## Projekt ausführen

### Mit Gradle-Befehlszeile

```bash
gradle run
```

### Ausführbares JAR erstellen

```bash
gradle jar
java -jar build/libs/project_rebuild-1.0.0.jar
```

## Funktionen

- **Benutzerauthentifizierung**: Ein auf BCrypt basierendes System für verschlüsselte Passwörter beim Login
- **Doppeltes Interface**:
  - Kundenschnittstelle (KundenUI): Durchsuchen und Reservieren von Fahrzeugen
  - Mitarbeiterinterface (MitarbeiterUI): Verwaltung von Fahrzeugen und Bestellungen
- **Fahrzeugverwaltung**: Anzeige verfügbarer Fahrzeuge und Details
- **Buchungssystem**: Erstellen und Verwalten von Mietbestellungen
- **Preisberechnung**: Automatische Berechnung der Mietpreise (inklusive Zusatzleistungen)
- **Sitzungsverwaltung**: Sichere Benutzer-Sitzungsverwaltung

## Entwicklung

### Projekt kompilieren

```bash
gradle build
```

### Tests ausführen

```bash
gradle test
```

### Build bereinigen

```bash
gradle clean
```

### Code-Richtlinien

- Verwendung des Adapter-Musters für Datenbankzugriffe
- Trennung von Service-Schicht und Datenbank-Zugriffsschicht
- Einhaltung der Java-Modularprojekt-Spezifikationen

## Datenbankkonfiguration

### Supabase-Konfiguration

Wenn Supabase verwendet wird:
1. Verbindungsinformationen im Supabase Dashboard abrufen
2. Verbindungszeichenfolge in die Konfigurationsdatei eintragen
3. Sicherstellen, dass der PostgreSQL-Verbindungspool aktiviert ist

### Lokale PostgreSQL

Wenn eine lokale PostgreSQL-Datenbank verwendet wird:
1. Sicherstellen, dass der PostgreSQL-Dienst läuft
2. Datenbank erstellen (falls erforderlich)
3. Korrekte Verbindungsinformationen konfigurieren

## Sicherheitshinweise

- ⚠️ **`config.properties` nicht in das Versionskontrollsystem committen**
- Verwenden Sie `.gitignore`, um die Konfigurationsdatei zu ignorieren
- Verwenden Sie in Produktionsumgebungen Umgebungsvariablen für sensible Informationen
- Passwörter werden mit BCrypt verschlüsselt gespeichert

## Fehlerbehebung

### Datenbankverbindung fehlgeschlagen

Überprüfen Sie, ob die Konfigurationsdatei korrekt erstellt ist und die richtigen Informationen enthält:
```bash
# Überprüfen, ob die Konfigurationsdatei existiert
ls -la src/main/resources/config.properties
```

### Java-Modul nicht gefunden

Stellen Sie sicher, dass Sie Gradle zum Ausführen verwenden und nicht die IDE:
```bash
gradle run
```

## Beiträge

1. Forken Sie das Projekt
2. Erstellen Sie einen Feature-Branch (`git checkout -b feature/AmazingFeature`)
3. Committen Sie Ihre Änderungen (`git commit -m 'Add some AmazingFeature'`)
4. Pushen Sie den Branch (`git push origin feature/AmazingFeature`)
5. Öffnen Sie einen Pull Request

## Lizenz

Dieses Projekt wird zu Bildungszwecken verwendet.

## Kontakt

Bei Fragen erstellen Sie bitte ein Issue.
