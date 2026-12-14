package patmal.workshops.student.impl.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.io.File;
import java.util.List;

/**
 * Facade for {@link WorkshopSystem}. It holds no data and no rules: every call is passed
 * to the manager for that area.
 * <p>
 * Unknown keys: lookups by an id that does not exist never throw. {@code getX(id)} returns
 * {@code null} and {@code getStudentsOfX(id)} returns an empty list.
 * <p>
 * Invalid operations throw {@link IllegalArgumentException} and leave the system unchanged,
 * including the id counters.
 */
@Component
public class WorkshopSystemImpl implements WorkshopSystem {
    private final InstructorManager instructors;
    private final WorkshopManager workshops;
    private final StudentManager students;
    private final TeamManager teams;
    private final ExportManager exports;
    private final ImportManager imports;

    @Autowired
    public WorkshopSystemImpl(InstructorManager instructors,
                              WorkshopManager workshops,
                              StudentManager students,
                              TeamManager teams,
                              ExportManager exports,
                              ImportManager imports) {
        this.instructors = instructors;
        this.workshops = workshops;
        this.students = students;
        this.teams = teams;
        this.exports = exports;
        this.imports = imports;
    }

    @Override
    public Instructor createInstructor(String id, String name, String email) {
        return instructors.create(id, name, email);
    }

    @Override
    public Workshop createWorkshop(String name, String description) {
        return workshops.create(name, description);
    }

    @Override
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        workshops.associate(instructor, workshop);
    }

    @Override
    public Student createStudent(String id, String name, String email) {
        return students.create(id, name, email);
    }

    @Override
    public Team createTeam(String name, Workshop workshop, List<String> members) {
        return teams.create(name, workshop, members);
    }

    @Override
    public List<Team> getTeams() {
        return teams.all();
    }

    @Override
    public Team getTeam(Integer id) {
        return teams.find(id);
    }

    @Override
    public List<Student> getStudents() {
        return students.all();
    }

    @Override
    public Student getStudent(String id) {
        return students.find(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return workshops.all();
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshops.find(id);
    }

    @Override
    public List<Instructor> getInstructors() {
        return instructors.all();
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructors.find(id);
    }

    @Override
    public List<Student> getFreeStudents() {
        return students.freeStudents();
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId) {
        return students.studentsOfInstructor(instructorId);
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        return students.studentsOfWorkshop(workshopId);
    }

    @Override
    public void exportInstructorsDataToJson(File targetFileName) {
        exports.exportInstructors(targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName) {
        exports.exportStudents(targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName) {
        exports.exportTeams(targetFileName);
    }

    @Override
    public List<Student> importStudentDataFromFile(File source) {
        return imports.importStudents(source);
    }
}
