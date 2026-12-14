package patmal.workshops.student.impl.logic;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class TeamManager {
    private static final Logger log = LogManager.getLogger(TeamManager.class);

    private final WorkshopRepository repository;
    private final WorkshopManager workshops;
    private final int minStudents;
    private final int maxStudents;
    private final int maxStudentsPerInstructor;

    @Autowired
    public TeamManager(WorkshopRepository repository,
                       WorkshopManager workshops,
                       @Value("${team.min-students}") int minStudents,
                       @Value("${team.max-students}") int maxStudents,
                       @Value("${instructor.max-students}") int maxStudentsPerInstructor) {
        this.repository = repository;
        this.workshops = workshops;
        this.minStudents = minStudents;
        this.maxStudents = maxStudents;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
        log.info("Created team manager");
    }

    @PostConstruct
    public void checkSettings() {
        log.info("Read settings team.min-students={}, team.max-students={}, instructor.max-students={}",
                minStudents, maxStudents, maxStudentsPerInstructor);
        if (minStudents <= 0 || maxStudents < minStudents || maxStudentsPerInstructor <= 0) {
            throw new IllegalStateException(
                    "Team settings are inconsistent: min=" + minStudents
                            + ", max=" + maxStudents
                            + ", instructorMax=" + maxStudentsPerInstructor);
        }
    }

    public Team create(String name, Workshop workshop, List<String> members) {
        WorkshopImpl target = workshops.resolveWorkshop(workshop);
        if (target.getInstructor() == null) {
            Checks.reject(log, "Workshop '" + target.getId() + "' has no instructor");
        }
        if (members == null || members.size() < minStudents) {
            Checks.reject(log, "A team must have at least " + minStudents + " students");
        }
        if (members.size() > maxStudents) {
            Checks.reject(log, "A team can have at most " + maxStudents + " students");
        }

        List<StudentImpl> teamStudents = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String memberId : members) {
            if (!seen.add(memberId)) {
                Checks.reject(log, "Student '" + memberId + "' is listed more than once");
            }
            StudentImpl student = repository.findStudent(memberId);
            if (student == null) {
                Checks.reject(log, "Student '" + memberId + "' does not exist");
            }
            if (!student.isFree()) {
                Checks.reject(log, "Student '" + memberId + "' is already in team '" + student.getTeamName() + "'");
            }
            teamStudents.add(student);
        }

        Instructor instructor = target.getInstructor();
        int already = repository.countStudentsOfInstructor(instructor);
        if (already + teamStudents.size() > maxStudentsPerInstructor) {
            Checks.reject(log, "Instructor '" + instructor.getId() + "' cannot have more than "
                    + maxStudentsPerInstructor + " students");
        }

        Team team = repository.addTeam(name, target, teamStudents);
        log.info("Created team {} ({}) with students {}", team.getId(), name, members);
        return team;
    }

    public List<Team> all() {
        return repository.findAllTeams();
    }

    public Team find(Integer id) {
        return repository.findTeam(id);
    }
}
