# Stundenplan Backend

Ein RESTful API Backend für eine Stundenplan-Anwendung, entwickelt als Schulprojekt im 2. Lehrjahr. Die Anwendung ermöglicht es Schülern, ihren Stundenplan einzusehen, während Lehrer zusätzlich die Möglichkeit haben, Stundenpläne zu verwalten und zu bearbeiten.

## 📋 Inhaltsverzeichnis

- [Überblick](#überblick)
- [Technologien](#technologien)
- [Features](#features)
- [Voraussetzungen](#voraussetzungen)
- [Installation](#installation)
- [Konfiguration](#konfiguration)
- [Verwendung](#verwendung)
- [API-Dokumentation](#api-dokumentation)
- [Rollen und Berechtigungen](#rollen-und-berechtigungen)
- [Projektstruktur](#projektstruktur)
- [Tests](#tests)
- [Entwicklung](#entwicklung)

## 🎯 Überblick

Dieses Backend-System wurde im Rahmen eines Schulprojekts entwickelt und bietet eine vollständige REST-API für die Verwaltung von Stundenplänen. Die Anwendung unterstützt rollenbasierte Zugriffskontrolle mit drei Hauptrollen: Administratoren, Lehrer und Schüler.

## 🛠 Technologien

- **Java 21** - Programmiersprache
- **Spring Boot 3.2.3** - Framework
- **Spring Security** - Authentifizierung und Autorisierung
- **JWT (JSON Web Tokens)** - Token-basierte Authentifizierung
- **PostgreSQL** - Datenbank
- **Spring Data JPA** - Datenbankzugriff
- **Lombok** - Reduzierung von Boilerplate-Code
- **OpenAPI/Swagger** - API-Dokumentation
- **Apache Commons CSV** - CSV-Import-Funktionalität
- **Apache POI** - Excel-Datei-Verarbeitung
- **Maven** - Build-Management

## ✨ Features

### Für alle Benutzer
- 🔐 JWT-basierte Authentifizierung mit Refresh-Token-Support
- 👤 Benutzerprofil-Verwaltung
- 📅 Stundenplan-Einsicht

### Für Schüler
- 📖 Anzeige des eigenen Stundenplans
- 👥 Anzeige zugewiesener Klassen und Kurse

### Für Lehrer
- ✏️ Erstellen und Bearbeiten von Unterrichtsstunden
- 📚 Verwaltung von Kursen
- 🏫 Verwaltung von Klassen
- 🚪 Verwaltung von Räumen
- 👨‍🎓 Erstellen und Verwalten von Schülern
- 📊 CSV-Import für Schülerdaten

### Für Administratoren
- 🔧 Vollständige Systemverwaltung
- 👥 Benutzerverwaltung
- 📋 Zugriff auf alle Daten

## 📦 Voraussetzungen

- Java 21 oder höher
- Maven 3.6+
- PostgreSQL 12+ (oder Docker für Container-basierte Installation)
- Git

## 🚀 Installation

1. **Repository klonen**
```bash
git clone https://github.com/Jafoson/FIAN232-Stundenplan-Backend.git
cd FIAN232-Stundenplan-Backend
```

2. **PostgreSQL-Datenbank einrichten**
```bash
# Datenbank erstellen
createdb stundenplan

# Oder mit Docker
docker run --name postgres-stundenplan \
  -e POSTGRES_DB=stundenplan \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres
```

3. **Anwendung bauen**
```bash
mvn clean install
```

4. **Anwendung starten**
```bash
mvn spring-boot:run
```

Die Anwendung läuft standardmäßig auf `http://localhost:9090`

## ⚙️ Konfiguration

Die Konfiguration erfolgt über `src/main/resources/application.properties`:

```properties
# Server-Port
server.port=9090

# Datenbank-Konfiguration
spring.datasource.url=jdbc:postgresql://localhost:5432/stundenplan
spring.datasource.username=postgres
spring.datasource.password=postgres

# JWT-Konfiguration
jwt.secret=MeinSuperGeheimesJWTSecretKey
jwt.access-token-expiration=3600000  # 1 Stunde in Millisekunden
jwt.refresh-token-expiration=86400000  # 24 Stunden in Millisekunden
```

**Wichtig:** Für Produktionsumgebungen sollte das JWT-Secret geändert und sicher aufbewahrt werden!

## 📖 Verwendung

### API-Dokumentation

Nach dem Start der Anwendung ist die interaktive API-Dokumentation verfügbar unter:
- **Swagger UI**: `http://localhost:9090/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:9090/v3/api-docs`

### Authentifizierung

1. **Registrierung/Login**
   - Endpoint: `POST /api/auth/login`
   - Body: `{ "username": "benutzername", "password": "passwort" }`
   - Response enthält `accessToken` und `refreshToken`

2. **API-Aufrufe**
   - Header hinzufügen: `Authorization: Bearer <accessToken>`

3. **Token erneuern**
   - Endpoint: `POST /api/auth/refresh`
   - Body: `{ "refreshToken": "<refreshToken>" }`

## 📚 API-Dokumentation

### Haupt-Endpunkte

#### Authentifizierung
- `POST /api/auth/login` - Benutzer-Login
- `POST /api/auth/refresh` - Token erneuern

#### Benutzer
- `GET /api/users/me` - Eigene Benutzerdaten abrufen
- `GET /api/users/students` - Alle Schüler abrufen
- `GET /api/users/teachers` - Alle Lehrer abrufen
- `POST /api/users` - Neuen Benutzer erstellen (Admin/Lehrer)
- `POST /api/users/student` - Neuen Schüler erstellen (Admin/Lehrer)

#### Unterrichtsstunden
- `GET /api/schedule/lessons/get/all` - Alle Stunden abrufen (Admin)
- `GET /api/schedule/lessons/get/assigned` - Zugewiesene Stunden abrufen (Lehrer/Schüler)
- `POST /api/schedule/lessons` - Neue Stunde erstellen (Lehrer)
- `PUT /api/schedule/lessons/{id}` - Stunde bearbeiten (Lehrer)
- `DELETE /api/schedule/lessons/{id}` - Stunde löschen (Lehrer)

#### Klassen
- `GET /api/schedule/classes/get/all` - Alle Klassen abrufen (Admin)
- `GET /api/schedule/classes/get/divided` - Zugewiesene Klassen abrufen (Lehrer/Schüler)
- `POST /api/schedule/classes` - Klasse erstellen (Lehrer)

#### Kurse
- `GET /api/schedule/courses/get/all` - Alle Kurse abrufen (Admin/Lehrer)
- `GET /api/schedule/courses/get/assigned` - Zugewiesene Kurse abrufen (Lehrer/Schüler)
- `POST /api/schedule/courses` - Kurs erstellen (Lehrer)

#### Räume
- `GET /api/schedule/rooms/get/all` - Alle Räume abrufen
- `POST /api/schedule/rooms` - Raum erstellen (Lehrer)

#### CSV-Import
- `POST /api/admin/import/students` - Schüler aus CSV-Datei importieren (Admin)

Eine vollständige API-Dokumentation ist über Swagger UI verfügbar.

## 🔐 Rollen und Berechtigungen

Das System unterstützt drei Rollen mit unterschiedlichen Berechtigungen:

### 👨‍🎓 STUDENTS (Schüler)
- ✅ Eigene Benutzerdaten anzeigen
- ✅ Zugewiesene Unterrichtsstunden anzeigen
- ✅ Zugewiesene Klassen und Kurse anzeigen
- ❌ Keine Bearbeitungsrechte

### 👨‍🏫 TEACHER (Lehrer)
- ✅ Alle Rechte von Schülern
- ✅ Unterrichtsstunden erstellen, bearbeiten und löschen
- ✅ Klassen, Kurse und Räume verwalten
- ✅ Schüler erstellen und verwalten
- ✅ CSV-Import durchführen

### 🔧 ADMIN (Administrator)
- ✅ Alle Rechte von Lehrern
- ✅ Vollständige Systemverwaltung
- ✅ Zugriff auf alle Daten ohne Einschränkungen

## 📁 Projektstruktur

```
src/
├── main/
│   ├── java/
│   │   └── de/bbs2wob/pixeldesaster/Stundenplan/
│   │       ├── config/          # Konfigurationsklassen (Security, OpenAPI)
│   │       ├── controller/      # REST-Controller
│   │       ├── dto/             # Data Transfer Objects
│   │       ├── enums/           # Enumerationen
│   │       ├── exception/       # Exception-Klassen
│   │       ├── model/           # JPA-Entitäten
│   │       ├── repository/      # JPA-Repositories
│   │       ├── security/        # Security-Komponenten (JWT)
│   │       ├── service/         # Business-Logik
│   │       └── util/            # Utility-Klassen
│   └── resources/
│       ├── application.properties
│       └── data.sql            # Initialdaten
└── test/
    └── java/                   # Unit-Tests
```

## 🧪 Tests

Tests ausführen:
```bash
mvn test
```

Die Tests verwenden H2 als In-Memory-Datenbank und Spring Security Test für die Authentifizierung.

## 💻 Entwicklung

### Entwicklungsumgebung einrichten

1. IDE (IntelliJ IDEA oder Eclipse) öffnen
2. Projekt als Maven-Projekt importieren
3. PostgreSQL-Datenbank konfigurieren
4. `application.properties` anpassen

### Code-Stil

- Java 21 Features werden verwendet
- Lombok reduziert Boilerplate-Code
- Spring Boot Best Practices werden befolgt

### Build

```bash
# Kompilieren
mvn compile

# Tests ausführen
mvn test

# JAR-Datei erstellen
mvn package

# Anwendung starten
java -jar target/Stundenplan-0.0.1-SNAPSHOT.jar
```

## 📝 Lizenz

Dieses Projekt wurde im Rahmen eines Schulprojekts entwickelt.

## 👥 Autoren

Entwickelt im 2. Lehrjahr als Schulprojekt.

---

**Hinweis:** Dieses Projekt wurde zu Lernzwecken entwickelt und ist nicht für den Produktionseinsatz optimiert. Für Produktionsumgebungen sollten zusätzliche Sicherheitsmaßnahmen, Fehlerbehandlung und Performance-Optimierungen implementiert werden.

