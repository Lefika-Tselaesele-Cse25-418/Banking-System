# CSE202 Banking System

Java 17, JavaFX, H2 database, Maven. Layers: model, dao, controller, view.

## Run in a Codespace
1. Add 10 sample records:
   mvn compile exec:java -Dexec.mainClass=bw.bac.banking.test.SampleData
2. Run the integration tests (13 checks):
   mvn compile exec:java -Dexec.mainClass=bw.bac.banking.test.IntegrationTest

## Run the GUI (needs a screen, e.g. a laptop with Java 17+)
   mvn compile exec:java -Dexec.mainClass=bw.bac.banking.Launcher
Login: thabo / pass1234
