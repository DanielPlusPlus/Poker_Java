# Poker

## EN

### Overview

Poker is a desktop five-card poker game written in Java with a Swing graphical
interface. It includes a single-player game against the computer, a local
two-player multiplayer mode, and a leaderboard. Oracle Database is used to
store player accounts and chip balances. The project was created during the
second year of studies at Kielce University of Technology.

### Features

- Create an account, log in, and delete an account.
- Play five-card poker against the computer.
- Play locally against another game client over TCP.
- Place bets, call, raise, or fold during a round.
- Exchange cards and compare hands to determine the winner.
- View the player leaderboard.
- Resize the game window; images and game elements scale with the window.
- A total of 90 automated unit and integration tests.

### Screenshots

![Login menu](screenshots/login_menu_screen.png)<br/>
![Login](screenshots/login_screen.png)<br/>
![Game menu](screenshots/game_menu_screen.png)<br/>
![Singleplayer](screenshots/singleplayer_screen.png)<br/>
![Leaderboard](screenshots/leaderboard_screen.png)<br/>
![Multiplayer](screenshots/multiplayer_screen.png)

### Technologies

- Java 18 language target (JDK 21 recommended)
- Swing and Java 2D
- Maven
- Oracle Database and Oracle JDBC
- JUnit 4/5 and Mockito
- jpackage and NSIS (Nullsoft Scriptable Install System) for the Windows application and installer

### Database Configuration

The Oracle Database service must be installed, running, and reachable before
starting the game. The application creates the `users` table and
`user_id_seq` sequence in the configured Oracle user's schema if they do not
exist. It does not install or start Oracle Database itself.

Copy `.env.example` to `.env` in the project directory and set the connection
values:

```dotenv
POKER_DB_URL=jdbc:oracle:thin:@//localhost:1521/xepdb1
POKER_DB_USERNAME=your_database_username
POKER_DB_PASSWORD=your_database_password
```

The default JDBC URL is
`jdbc:oracle:thin:@//localhost:1521/xepdb1`. JVM properties
(`poker.db.url`, `poker.db.username`, `poker.db.password`) and process
environment variables take precedence over values in `.env`. Never commit a
`.env` file containing real credentials.

### Build and Test

Run the unit tests and package the application JAR with Maven:

```powershell
mvn clean test
mvn package
```

The JAR is written to `target/Poker.jar`. To run the desktop application from
an IDE, use `main.Main` as the entry point and include the Maven dependencies
on the classpath.

The default test run executes 76 tests. The 14 Oracle integration tests are
excluded from it, bringing the total to 90. They require a reachable Oracle
instance and can create or drop the `users` table. Run them only against a
disposable test schema:

```powershell
mvn -Poracle-integration test
```

### Windows Installer

Requirements: Maven, JDK 21 (including jpackage), and NSIS. From the project
root, run:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\build-installer.ps1
```

The script runs the Maven tests, bundles runtime dependencies and assets,
creates an application image with a bundled Java runtime, and builds
`PokerInstaller.exe` using `Poker.nsi`. The installer is written to the project
root. During installation, enter the Oracle JDBC URL, username, and password.
The installed application's `.env` is stored under its installation directory
and is removed when the application is uninstalled.

### Local Multiplayer

On one computer, start `Poker.exe` twice. In both game windows, choose
**MULTIPLAYER** to connect to the local game server. The instance that binds
the server port hosts the match; the other connects as a client. The default
TCP port is `12345`; it can be changed with the `poker.server.port` JVM
property. The server host defaults to `localhost` and can be changed with
`poker.server.host`.

### Project Structure

```text
.
├── assets/
│   ├── images/                  # graphics
│   └── music/                   # audio
├── screenshots/                 # screenshots
├── scripts/                     # PowerShell build and configuration helpers
├── src/
│   ├── main/java/               # application source
│   └── test/java/               # unit and database integration tests
├── .env.example                 # sample Oracle connection configuration
├── Poker.nsi                    # NSIS installer script
├── pom.xml                      # Maven build and test configuration
└── README.md                    # this file
```

## PL

### Opis

Poker to desktopowa gra w pokera pięciokartowego napisana w Javie z
graficznym interfejsem Swing. Zawiera tryb jednoosobowy przeciwko komputerowi,
lokalny tryb multiplayer dla dwóch klientów oraz ranking graczy. Aplikacja
wykorzystuje bazę Oracle do przechowywania kont i stanu żetonów. Projekt
został stworzony na drugim roku studiów na Politechnice Świętokrzyskiej.

### Funkcjonalności

- Rejestracja, logowanie i usuwanie konta.
- Gra w pięciokartowego pokera przeciwko komputerowi.
- Lokalna gra przeciwko drugiemu klientowi przez TCP.
- Licytacja: zakład, call, raise i fold.
- Wymiana kart i porównywanie układów w celu ustalenia zwycięzcy.
- Ranking graczy.
- Skalowanie okna gry, elementów interfejsu i grafik.
- Łącznie 90 zautomatyzowanych testów jednostkowych i integracyjnych.

### Screeny

![Menu logowania](screenshots/login_menu_screen.png)<br/>
![Logowanie](screenshots/login_screen.png)<br/>
![Menu gry](screenshots/game_menu_screen.png)<br/>
![Tryb jednoosobowy](screenshots/singleplayer_screen.png)<br/>
![Tablica wyników](screenshots/leaderboard_screen.png)<br/>
![Tryb wieloosobowy](screenshots/multiplayer_screen.png)

### Technologie

- Java z docelową wersją języka 18 (zalecany JDK 21)
- Swing i Java 2D
- Maven
- Oracle Database i Oracle JDBC
- JUnit 4/5 i Mockito
- jpackage i NSIS (Nullsoft Scriptable Install System) do przygotowania aplikacji oraz instalatora Windows

### Konfiguracja bazy danych

Przed uruchomieniem gry usługa Oracle Database musi być zainstalowana,
uruchomiona i dostępna pod skonfigurowanym adresem. Aplikacja utworzy tabelę
`users` i sekwencję `user_id_seq` w schemacie wskazanego użytkownika Oracle,
jeśli jeszcze nie istnieją. Nie instaluje ani nie uruchamia samej bazy Oracle.

Skopiuj `.env.example` do pliku `.env` w katalogu projektu i uzupełnij dane:

```dotenv
POKER_DB_URL=jdbc:oracle:thin:@//localhost:1521/xepdb1
POKER_DB_USERNAME=your_database_username
POKER_DB_PASSWORD=your_database_password
```

Domyślny adres JDBC to
`jdbc:oracle:thin:@//localhost:1521/xepdb1`. Właściwości JVM
(`poker.db.url`, `poker.db.username`, `poker.db.password`) oraz zmienne
środowiskowe mają pierwszeństwo przed wartościami z `.env`. Nie commituj pliku
`.env` zawierającego prawdziwe dane dostępowe.

### Budowanie i testy

Uruchom testy jednostkowe i zbuduj JAR poleceniami Maven:

```powershell
mvn clean test
mvn package
```

Plik JAR powstanie w `target/Poker.jar`. Aby uruchomić aplikację z IDE,
ustaw `main.Main` jako klasę startową i uwzględnij zależności Maven na
classpathie.

Domyślne uruchomienie obejmuje 76 testów. Dodatkowe 14 testów integracyjnych
Oracle jest wyłączonych z domyślnego zestawu, co daje łącznie 90 testów.
Wymagają dostępnej bazy Oracle i mogą tworzyć lub usuwać tabelę `users`.
Uruchamiaj je wyłącznie na tymczasowym schemacie testowym:

```powershell
mvn -Poracle-integration test
```

### Instalator Windows

Wymagane są: Maven, JDK 21 (z jpackage) oraz NSIS. W katalogu głównym
projektu uruchom:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\build-installer.ps1
```

Skrypt uruchamia testy Maven, dołącza zależności i zasoby, tworzy obraz
aplikacji z własnym runtime Javy, a następnie buduje `PokerInstaller.exe`
przy użyciu `Poker.nsi`. Instalator powstaje w katalogu głównym projektu.
Podczas instalacji podaj adres JDBC, nazwę użytkownika i hasło do Oracle.
Plik `.env` zainstalowanej aplikacji znajduje się w jej katalogu instalacyjnym
i jest usuwany podczas odinstalowania.

### Lokalny multiplayer

Na jednym komputerze uruchom dwie instancje `Poker.exe`. W obu oknach gry
wybierz **MULTIPLAYER**, aby połączyć się z lokalnym serwerem gry. Instancja,
która zajmie port serwera, obsłuży mecz; druga połączy się jako klient.
Domyślny port TCP to `12345`; można go zmienić właściwością JVM
`poker.server.port`. Domyślnym hostem jest `localhost`; można go zmienić
właściwością `poker.server.host`.

### Struktura projektu

```text
.
├── assets/
│   ├── images/                  # zasoby graficzne
│   └── music/                   # zasoby dźwiękowe
├── screenshots/                 # zrzuty ekranu
├── scripts/                     # skrypty PowerShell do budowania i konfiguracji
├── src/
│   ├── main/java/               # kod aplikacji
│   └── test/java/               # testy jednostkowe i integracyjne bazy danych
├── .env.example                 # przykładowa konfiguracja połączenia z Oracle
├── Poker.nsi                    # skrypt instalatora NSIS
├── pom.xml                      # konfiguracja Maven, kompilacji i testów
└── README.md                    # ten plik
```