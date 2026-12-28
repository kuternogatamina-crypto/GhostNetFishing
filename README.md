# Ghost Net Fishing

Fallstudie IPWA02-01 (IU), Prototyp zum Melden und Bergen von Geisternetzen.

## Voraussetzungen

- JDK 17 oder neuer
- Apache Tomcat 10.1

Eine Datenbank muss nicht installiert werden. H2 legt sie beim ersten
Start selbst unter ~/ghostnetfishing an.

## Starten

In Eclipse als Maven-Projekt importieren und mit Run As > Run on Server
auf Tomcat 10.1 starten. Danach im Browser:

http://localhost:8080/GhostNetFishing/

(bei mir lief Tomcat auf Port 8081, dann entsprechend anpassen)

## Testzugänge

Beim Start werden Beispielnetze und drei Konten angelegt:
anna, ben und clara, jeweils mit dem Passwort geisternetz.

Tamina Kuternoga
