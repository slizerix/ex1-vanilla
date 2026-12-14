package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;

import java.util.List;

@Component
public class StudentManager {
    private static final Logger log = LogManager.getLogger(StudentManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public StudentManager(WorkshopRepository repository) {
        this.repository = repository;
        log.info("Created student manager");
    }

    public Student create(String id, String name, String email) {
        Checks.requireId(log, id);
        Checks.requireEmail(log, email);
        if (repository.findStudent(id) != null) {
            Checks.reject(log, "Student with id '" + id + "' already exists");
        }
        StudentImpl student = new StudentImpl(id, name, email);
        repository.addStudent(student);
        log.info("Created student {} ({})", id, email);
        return student;
    }

    public List<Student> all() {
        return repository.findAllStudents();
    }

    public Student find(String id) {
        return repository.findStudent(id);
    }

    public List<Student> freeStudents() {
        return repository.findFreeStudents();
    }

    public List<Student> studentsOfInstructor(String instructorId) {
        if (repository.findInstructor(instructorId) == null) {
            return List.of();
        }
        return repository.findStudentsOfInstructor(repository.findInstructor(instructorId));
    }

    public List<Student> studentsOfWorkshop(Integer workshopId) {
        if (repository.findWorkshop(workshopId) == null) {
            return List.of();
        }
        return repository.findStudentsOfWorkshop(repository.findWorkshop(workshopId));
    }
}
