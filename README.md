# Workshop Registration (EX2 – Maven Evolution)

Multi-module Maven project for the workshop registration system.

```
workshops          aggregator and parent (this folder)
|-- core           aggregator and parent of the implementation
|   |-- model-impl implementations of the model interfaces
|   `-- logic-impl WorkshopSystem implementation
`-- app            command line demo; builds workshop-cli.jar
```

`mvn clean install` from this folder builds every module, runs the course tester in the `verify` phase, and installs the uber jar.

## One-time: install the API and tester jars

The 2.0 jars are not on Maven Central. They are in `lib/`. Install them into the local repository once per machine:

```
mvn install:install-file -Dfile=lib/model-2.0.jar -DpomFile=lib/model-2.0.pom
mvn install:install-file -Dfile=lib/logic-2.0.jar -DpomFile=lib/logic-2.0.pom
mvn install:install-file -Dfile=lib/workshop-tester-2.0.jar -DpomFile=lib/workshop-tester-2.0.pom
```

Each jar ships with a pom whose parent (`patmal.workshops:workshops-aggregator`) is not published, so Maven cannot resolve it. The pom files above are the same coordinates without that parent. The logic jar still does not declare its dependency on model inside the jar, so every module that uses logic also declares model.

## Build and run

```
mvn clean install
java -jar app/target/workshop-cli.jar
java -jar app/target/workshop-cli.jar path\to\students.csv
```

The demo creates an instructor with two workshops, loads students from CSV (the bundled file, or the path you pass), keeps one student free, and writes `instructors.json`, `students.json` and `teams.json` in the current directory.

To run the tester on the uber jar by hand:

```
java -cp "lib/workshop-tester-2.0.jar;app/target/workshop-cli.jar" patmal.workshops.main.Main
```

## Libraries

Versions are properties in the root pom, and the coordinates are declared once in `dependencyManagement`. A module lists a dependency without a version.

| Library | Why | Where |
|---|---|---|
| Log4j 2 (`log4j-api`, `log4j-core`) | Logging. Log4j 2 is self-contained, so it does not pull in SLF4J. `log4j-core` is `runtime`. Configuration is `app/src/main/resources/log4j2.xml`. | logic-impl, app |
| commons-validator | `EmailValidator` rejects a null or invalid address in `createStudent` and `createInstructor`. | logic-impl |
| Jackson `jackson-databind` | Builds the three JSON exports as trees, so a nested object never points back at an ancestor. | logic-impl |
| commons-csv | Reads the student CSV (header, quoted values, empty lines). | logic-impl |
| workshop-tester | Runs during `verify`. Scope is `test`, so it is not packed into `workshop-cli.jar`. | app |

`mvn dependency:tree` shows what each library brings with it. commons-validator brings Commons BeanUtils, Commons Digester, Commons Collections and Commons Logging. Jackson brings jackson-core and jackson-annotations.
