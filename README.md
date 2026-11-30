# CSE202 Banking System

Layers (package `bw.bac.banking`): `model` (domain) -> `dao` (JDBC/H2) -> `controller` -> `view` (JavaFX).

## jGRASP setup
1. Download the **H2** jar (h2database.com -> Download -> "Platform-Independent Zip" -> bin/h2-*.jar).
   jGRASP: Settings > PATH/CLASSPATH > Workspace > CLASSPATH > New, add the jar.
2. For the GUI, download the **JavaFX SDK** (gluonhq.com/products/javafx). Then in
   Settings > Compiler Settings > Workspace > Flags/Args, set Compile args AND Run args (VM) to:
   --module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls
3. Open the project folder `src/main/java` as the workspace and compile all (Build > Compile).

## Run order
1. `test/SampleData`      - inserts 10 sample customers (password for all: pass1234)
2. `MainApp`              - the JavaFX application
3. `test/IntegrationTest` - prints PASS/FAIL for the full flow (screenshot this for your report)

The database is created in `./data/` next to wherever you run from. Delete that folder to reset.

## VS Code (Maven)
Install JDK 17+, the "Extension Pack for Java" and open this folder. Wait for Maven to download dependencies.
Then use the Run button above `main` in: `test/SampleData`, `Launcher` (the GUI), `test/IntegrationTest`.

## GitHub Codespaces (GUI)
Push the project (with the .devcontainer folder) to GitHub, open it in a Codespace, then:
1. Open the **Ports** tab, click the globe icon next to port 6080 (Desktop), password: `vscode`, click Connect.
2. In the Codespace terminal:  `mvn compile exec:java -Dexec.mainClass=bw.bac.banking.test.SampleData`
3. Then the GUI:  `mvn compile exec:java -Dexec.mainClass=bw.bac.banking.Launcher`  (it appears in the browser desktop)
4. Tests:  `mvn compile exec:java -Dexec.mainClass=bw.bac.banking.test.IntegrationTest`
