package patmal.workshops.student.impl.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.WorkshopConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Small demo. With no arguments the students come from the bundled students.csv.
 * Pass a path to use another CSV file instead.
 */
public class Main {
    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(WorkshopConfiguration.class)) {
            WorkshopSystem system = context.getBean(WorkshopSystem.class);

            Instructor dana = system.createInstructor("i1", "Dana Levi", "dana.levi@univ.edu");
            Workshop java = system.createWorkshop("Java Workshop", "Introduction to Java");
            Workshop web = system.createWorkshop("Web Development", "HTML, CSS and JavaScript");
            system.associateWorkshopWithInstructor(dana, java);
            system.associateWorkshopWithInstructor(dana, web);

            File studentsFile = studentsFile(args);
            List<Student> imported = system.importStudentDataFromFile(studentsFile);
            system.createTeam("Alpha", java, List.of("s1", "s2"));

            system.exportInstructorsDataToJson(new File("instructors.json"));
            system.exportStudentsDataToJson(new File("students.json"));
            system.exportTeamsDataToJson(new File("teams.json"));

            log.info("Demo ready: instructor {} teaches {} and {}", dana.getId(), java.getName(), web.getName());
            log.info("Imported {} students from {}; {} stayed free",
                    imported.size(), studentsFile.getPath(), system.getFreeStudents().size());
            log.info("Wrote instructors.json, students.json and teams.json in {}", new File(".").getAbsolutePath());
        }
    }

    private static File studentsFile(String[] args) throws IOException {
        if (args.length > 0) {
            return new File(args[0]);
        }
        File copy = File.createTempFile("students", ".csv");
        copy.deleteOnExit();
        try (InputStream in = Main.class.getResourceAsStream("/students.csv")) {
            if (in == null) {
                throw new IOException("students.csv is missing from the application resources");
            }
            Files.copy(in, copy.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        return copy;
    }
}
