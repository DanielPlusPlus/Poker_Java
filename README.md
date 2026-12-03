# Poker Java

This repository contains a five-card poker game written in Java with Swing and
Maven. It uses Oracle SQL for account and chip persistence and provides a local
two-client TCP multiplayer mode. Unit tests use JUnit.

## Configuration

Copy `.env.example` to `.env`, or run
`powershell -ExecutionPolicy Bypass -File scripts/generate-env.ps1`, and enter
the Oracle connection details. The application reads `POKER_DB_URL`,
`POKER_DB_USERNAME`, and `POKER_DB_PASSWORD` from `.env`. JVM properties and
process environment variables take precedence over `.env`. The default Oracle
URL is `jdbc:oracle:thin:@//localhost:1521/xepdb1`.

## Build and test

Run `mvn test` from the `POKER` module for unit tests. Database integration
tests require a reachable Oracle instance and a user with permission to create
and drop the application schema; run them with
`mvn -Poracle-integration test`.

## Multiplayer

Start `server_client.Server`, then start two game clients. The server listens
on port `12345` by default; override it with
`-Dpoker.server.port=<port>`. Clients use the same system property and connect
to `localhost` unless `-Dpoker.server.host=<host>` is supplied.
