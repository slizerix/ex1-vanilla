package patmal.workshops.student.impl.logic.repository;

import jakarta.annotation.PreDestroy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class InMemoryWorkshopRepository implements WorkshopRepository {
    private static final Logger log = LogManager.getLogger(InMemoryWorkshopRepository.class);

    private final Map<String, InstructorImpl> instructors = new LinkedHashMap<>();
    private final Map<String, StudentImpl> students = new LinkedHashMap<>();
    private final Map<Integer, WorkshopImpl> workshops = new LinkedHashMap<>();
    private final Map<Integer, TeamImpl> teams = new LinkedHashMap<>();
    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    public InMemoryWorkshopRepository() {
        log.info("Created in-memory workshop repository");
    }

    @Override
    public void addInstructor(InstructorImpl instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public InstructorImpl findInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<Instructor> findAllInstructors() {
        return new ArrayList<>(instructors.values());
    }

    @Override
    public void addStudent(StudentImpl student) {
        students.put(student.getId(), student);
    }

    @Override
    public StudentImpl findStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<Student> findAllStudents() {
        return new ArrayList<>(students.values());
    }

    @Override
    public List<Student> findFreeStudents() {
        List<Student> free = new ArrayList<>();
        for (StudentImpl student : students.values()) {
            if (student.isFree()) {
                free.add(student);
            }
        }
        return free;
    }

    @Override
    public WorkshopImpl addWorkshop(String name, String description) {
        WorkshopImpl workshop = new WorkshopImpl(nextWorkshopId, name, description);
        workshops.put(workshop.getId(), workshop);
        nextWorkshopId++;
        return workshop;
    }

    @Override
    public WorkshopImpl findWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<Workshop> findAllWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public void associate(InstructorImpl instructor, WorkshopImpl workshop) {
        Instructor current = workshop.getInstructor();
        if (current == instructor) {
            return;
        }
        if (current instanceof InstructorImpl previous) {
            previous.removeWorkshop(workshop);
        }
        workshop.setInstructor(instructor);
        instructor.addWorkshop(workshop);
    }

    @Override
    public Team addTeam(String name, WorkshopImpl workshop, List<StudentImpl> students) {
        TeamImpl team = new TeamImpl(nextTeamId, name, workshop, students);
        teams.put(team.getId(), team);
        nextTeamId++;
        for (StudentImpl student : students) {
            student.setTeam(team);
        }
        return team;
    }

    @Override
    public Team findTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<Team> findAllTeams() {
        return new ArrayList<>(teams.values());
    }

    @Override
    public List<Student> findStudentsOfInstructor(Instructor instructor) {
        List<Student> result = new ArrayList<>();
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
    public List<Student> findStudentsOfWorkshop(Workshop workshop) {
        List<Student> result = new ArrayList<>();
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
    public int countStudentsOfInstructor(Instructor instructor) {
        return findStudentsOfInstructor(instructor).size();
    }

    @PreDestroy
    public void logContentsOnClose() {
        log.info("Repository closing with {} students, {} teams and {} workshops",
                students.size(), teams.size(), workshops.size());
    }
}
