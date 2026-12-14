package patmal.workshops.student.impl.logic;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class ImportManager {
    private static final Logger log = LogManager.getLogger(ImportManager.class);
    private static final List<String> STUDENT_CSV_HEADER = List.of("id", "name", "email");

    private final StudentManager students;

    @Autowired
    public ImportManager(StudentManager students) {
        this.students = students;
        log.info("Created import manager");
    }

    public List<Student> importStudents(File source) {
        if (source == null) {
            throw new UncheckedIOException(new IOException("Student CSV file is null"));
        }
        log.info("Importing students from {}", source.getPath());
        try (CSVParser parser = CSVParser.parse(source, StandardCharsets.UTF_8, studentCsvFormat())) {
            if (!parser.getHeaderNames().equals(STUDENT_CSV_HEADER)) {
                Checks.reject(log, "CSV header must be id,name,email but was " + parser.getHeaderNames());
            }
            List<Student> created = new ArrayList<>();
            for (CSVRecord record : parser) {
                if (record.size() != STUDENT_CSV_HEADER.size()) {
                    Checks.reject(log, "CSV line " + record.getRecordNumber()
                            + " has the wrong number of values: " + record.size());
                }
                created.add(students.create(record.get(0), record.get(1), record.get(2)));
            }
            log.info("Imported {} students from {}", created.size(), source.getPath());
            return created;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static CSVFormat studentCsvFormat() {
        return CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();
    }
}
