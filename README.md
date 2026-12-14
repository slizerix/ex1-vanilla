# Workshop Registration (EX3 – Spring Evolution)

Multi-module Maven project for the workshop registration system. The logic runs inside a Spring container: a facade delegates to managers, and an in-memory repository is the only component that stores data.

```
workshops          aggregator and parent (this folder)
|-- core           aggregator and parent of the implementation
|   |-- model-impl plain model objects (not Spring beans)
|   `-- logic-impl configuration, factory, managers, repository
`-- app            command line demo; builds workshop-cli.jar
```

`mvn clean install` from this folder builds every module, runs the course tester in the `verify` phase, and installs the uber jar.

## One-time: install the API and tester jars

The jars are not on Maven Central. They are in `lib/`. Install them into the local repository once per machine:

```
mvn install:install-file -Dfile=lib/model-2.0.jar -DpomFile=lib/model-2.0.pom
mvn install:install-file -Dfile=lib/logic-2.0.jar -DpomFile=lib/logic-2.0.pom
mvn install:install-file -Dfile=lib/workshop-tester-3.0.jar -DpomFile=lib/workshop-tester-3.0.pom
```

Each jar ships with a pom whose parent (`patmal.workshops:workshops-aggregator`) is not published, so Maven cannot resolve it. The pom files above are the same coordinates without that parent. The logic jar still does not declare its dependency on model inside the jar, so every module that uses logic also declares model.

## Build and run

```
mvn clean install
java -jar app/target/workshop-cli.jar
java -jar app/target/workshop-cli.jar path\to\students.csv
```

The demo starts an `AnnotationConfigApplicationContext`, asks it for the `WorkshopSystem` bean, creates an instructor with two workshops, loads students from CSV, keeps one student free, and writes `instructors.json`, `students.json` and `teams.json` in the current directory. The log shows each bean being created, the three settings being read, and the repository counts when the container closes.

To run the tester on the uber jar by hand:

```
java -cp "lib/workshop-tester-3.0.jar;app/target/workshop-cli.jar" patmal.workshops.main.Main
```

The tester does not use Spring. It calls `patmal.workshops.student.impl.WorkshopSystemFactory.create()`, which starts a new container for every flow.

## Overriding a setting from the command line

```
java -Dteam.max-students=2 -jar app/target/workshop-cli.jar
```

A team of 3 is then rejected, and the log shows `team.max-students=2`, without editing `application.properties`.

`@Value` reads the Spring `Environment`. That environment looks at JVM system properties before the file loaded by `@PropertySource`, so `-Dteam.max-students=2` replaces the value from `application.properties` for that process only.

## Libraries

Versions are properties in the root pom. Spring's versions come from `spring-framework-bom`, imported once in `dependencyManagement`. A module lists a dependency without a version.

| Library | Why | Where |
|---|---|---|
| `spring-context` | The container, component scan, `@Value` and `@PropertySource`. The BOM also brings `spring-aop`, `spring-beans`, `spring-core`, `spring-expression` and `spring-jcl`. | logic-impl, app |
| `jakarta.annotation-api` | `@PostConstruct` (reject inconsistent limits) and `@PreDestroy` (log repository counts on shutdown). | logic-impl |
| Log4j 2 (`log4j-api`, `log4j-core`) | Logging. Log4j 2 is self-contained, so it does not pull in SLF4J. `log4j-core` is `runtime`. Configuration is `app/src/main/resources/log4j2.xml`. | logic-impl, app |
| commons-validator | `EmailValidator` rejects a null or invalid address in `createStudent` and `createInstructor`. Its `commons-logging` dependency is excluded, because `spring-jcl` already provides that API. | logic-impl |
| Jackson `jackson-databind` | Builds the three JSON exports as trees, so a nested object never points back at an ancestor. | logic-impl |
| commons-csv | Reads the student CSV (header, quoted values, empty lines). | logic-impl |
| workshop-tester 3.0 | Runs during `verify`. Scope is `test`, so it is not packed into `workshop-cli.jar`. | app |

`mvn dependency:tree` shows what each library brings with it. commons-validator brings Commons BeanUtils, Commons Digester, Commons Collections and Commons Logging. Jackson brings jackson-core and jackson-annotations.

The team limits live only in `core/logic-impl/src/main/resources/application.properties`:

```
team.min-students=1
team.max-students=3
instructor.max-students=5
```
