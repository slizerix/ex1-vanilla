package patmal.workshops.student.impl.logic.repository;

import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.List;

/**
 * The only place that stores the system and hands out workshop and team ids.
 * Managers depend on this interface, not on the in-memory implementation.
 */
public interface WorkshopRepository {
    void addInstructor(InstructorImpl instructor);

    InstructorImpl findInstructor(String id);

    List<Instructor> findAllInstructors();

    void addStudent(StudentImpl student);

    StudentImpl findStudent(String id);

    List<Student> findAllStudents();

    List<Student> findFreeStudents();

    WorkshopImpl addWorkshop(String name, String description);

    WorkshopImpl findWorkshop(Integer id);

    List<Workshop> findAllWorkshops();

    void associate(InstructorImpl instructor, WorkshopImpl workshop);

    Team addTeam(String name, WorkshopImpl workshop, List<StudentImpl> students);

    Team findTeam(Integer id);

    List<Team> findAllTeams();

    List<Student> findStudentsOfInstructor(Instructor instructor);

    List<Student> findStudentsOfWorkshop(Workshop workshop);

    int countStudentsOfInstructor(Instructor instructor);
}
