package patmal.workshops.student.impl.logic;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * In-memory implementation of {@link WorkshopSystem}.
 * <p>
 * Unknown keys: lookups by an id that does not exist never throw. {@code getX(id)} returns
 * {@code null} and {@code getStudentsOfX(id)} returns an empty list.
 * <p>
 * Invalid operations throw {@link IllegalArgumentException}. Every request is fully validated
 * before any state is changed, so a rejected operation leaves the system (including the id
 * counters) exactly as it was. An invalid or missing e-mail is rejected the same way.
 */
public class WorkshopSystemImpl implements WorkshopSystem {
    private static final Logger log = LogManager.getLogger(WorkshopSystemImpl.class);
    private static final List<String> STUDENT_CSV_HEADER = List.of("id", "name", "email");

    private final Map<String, InstructorImpl> instructors = new LinkedHashMap<>();
    private final Map<String, StudentImpl> students = new LinkedHashMap<>();
    private final Map<Integer, WorkshopImpl> workshops = new LinkedHashMap<>();
    private final Map<Integer, TeamImpl> teams = new LinkedHashMap<>();
    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    public WorkshopSystemImpl() {
    }

    @Override
    public Instructor createInstructor(String id, String name, String email) {
        requireId(id);
        requireEmail(email);
        if (instructors.containsKey(id)) {
            reject("Instructor with id '" + id + "' already exists");
        }
        InstructorImpl instructor = new InstructorImpl(id, name, email);
        instructors.put(id, instructor);
        log.info("Created instructor {} ({})", id, email);
        return instructor;
    }

    @Override
    public Workshop createWorkshop(String name, String description) {
        WorkshopImpl workshop = new WorkshopImpl(nextWorkshopId, name, description);
        workshops.put(workshop.getId(), workshop);
        nextWorkshopId++;
        log.info("Created workshop {} ({})", workshop.getId(), name);
        return workshop;
    }

    @Override
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        InstructorImpl newInstructor = resolveInstructor(instructor);
        WorkshopImpl target = resolveWorkshop(workshop);

        Instructor current = target.getInstructor();
        if (current == newInstructor) {
            return;
        }
        if (current instanceof InstructorImpl previous) {
            previous.removeWorkshop(target);
        }
        target.setInstructor(newInstructor);
        newInstructor.addWorkshop(target);
        log.info("Associated workshop {} with instructor {}", target.getId(), newInstructor.getId());
    }

    @Override
    public Student createStudent(String id, String name, String email) {
        requireId(id);
        requireEmail(email);
        if (students.containsKey(id)) {
            reject("Student with id '" + id + "' already exists");
        }
        StudentImpl student = new StudentImpl(id, name, email);
        students.put(id, student);
        log.info("Created student {} ({})", id, email);
        return student;
    }

    @Override
    public Team createTeam(String name, Workshop workshop, List<String> members) {
        WorkshopImpl target = resolveWorkshop(workshop);
        if (members == null || members.isEmpty()) {
            reject("A team must have at least one member");
        }

        List<StudentImpl> teamStudents = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String memberId : members) {
            if (!seen.add(memberId)) {
                reject("Student '" + memberId + "' is listed more than once");
            }
            StudentImpl student = students.get(memberId);
            if (student == null) {
                reject("Student '" + memberId + "' does not exist");
            }
            if (!student.isFree()) {
                reject("Student '" + memberId + "' is already in team '" + student.getTeamName() + "'");
            }
            teamStudents.add(student);
        }

        TeamImpl team = new TeamImpl(nextTeamId, name, target, teamStudents);
        teams.put(team.getId(), team);
        nextTeamId++;
        for (StudentImpl student : teamStudents) {
            student.setTeam(team);
        }
        log.info("Created team {} ({}) with students {}", team.getId(), name, members);
        return team;
    }

    @Override
    public List<Team> getTeams() {
        return new ArrayList<>(teams.values());
    }

    @Override
    public Team getTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Student> getStudents() {
        return new ArrayList<>(students.values());
    }

    @Override
    public Student getStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return new ArrayList<>(instructors.values());
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Student> getFreeStudents() {
        List<Student> result = new ArrayList<>();
        for (StudentImpl student : students.values()) {
            if (student.isFree()) {
                result.add(student);
            }
        }
        return result;
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId) {
        List<Student> result = new ArrayList<>();
        InstructorImpl instructor = instructors.get(instructorId);
        if (instructor == null) {
            return result;
        }
        for (TeamImpl team : teams.values()) {
            if (team.getWorkshop().getInstructor() == instructor) {
                result.addAll(team.getStudents());
            }
        }
        return result;
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        List<Student> result = new ArrayList<>();
        WorkshopImpl workshop = workshops.get(workshopId);
        if (workshop == null) {
            return result;
        }
        for (TeamImpl team : teams.values()) {
            if (team.getWorkshop() == workshop) {
                result.addAll(team.getStudents());
            }
        }
        return result;
    }

    @Override
    public void exportInstructorsDataToJson(File targetFileName) {
        JsonExports.writeInstructors(getInstructors(), getTeams(), targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName) {
        JsonExports.writeStudents(getStudents(), getTeams(), targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName) {
        JsonExports.writeTeams(getTeams(), targetFileName);
    }

    @Override
    public List<Student> importStudentDataFromFile(File source) {
        if (source == null) {
            throw new UncheckedIOException(new IOException("Student CSV file is null"));
        }
        log.info("Importing students from {}", source.getPath());
        try (CSVParser parser = CSVParser.parse(source, StandardCharsets.UTF_8, studentCsvFormat())) {
            if (!parser.getHeaderNames().equals(STUDENT_CSV_HEADER)) {
                reject("CSV header must be id,name,email but was " + parser.getHeaderNames());
            }
            List<Student> created = new ArrayList<>();
            for (CSVRecord record : parser) {
                if (record.size() != STUDENT_CSV_HEADER.size()) {
                    reject("CSV line " + record.getRecordNumber() + " must have 3 values but has " + record.size());
                }
                created.add(createStudent(record.get(0), record.get(1), record.get(2)));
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

    private static void requireId(String id) {
        if (id == null || id.isBlank()) {
            reject("Id must not be empty");
        }
    }

    private static void requireEmail(String email) {
        if (!EmailValidator.getInstance().isValid(email)) {
            reject("Invalid e-mail address: " + email);
        }
    }

    private static void reject(String message) {
        log.warn("Rejected operation: {}", message);
        throw new IllegalArgumentException(message);
    }

    private InstructorImpl resolveInstructor(Instructor instructor) {
        if (instructor == null) {
            reject("Instructor must not be null");
        }
        InstructorImpl known = instructors.get(instructor.getId());
        if (known == null) {
            reject("Unknown instructor '" + instructor.getId() + "'");
        }
        return known;
    }

    private WorkshopImpl resolveWorkshop(Workshop workshop) {
        if (workshop == null) {
            reject("Workshop must not be null");
        }
        WorkshopImpl known = workshops.get(workshop.getId());
        if (known == null) {
            reject("Unknown workshop '" + workshop.getId() + "'");
        }
        return known;
    }
}
