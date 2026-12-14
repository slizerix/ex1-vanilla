package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;

import java.util.List;

@Component
public class InstructorManager {
    private static final Logger log = LogManager.getLogger(InstructorManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public InstructorManager(WorkshopRepository repository) {
        this.repository = repository;
        log.info("Created instructor manager");
    }

    public Instructor create(String id, String name, String email) {
        Checks.requireId(log, id);
        Checks.requireEmail(log, email);
        if (repository.findInstructor(id) != null) {
            Checks.reject(log, "Instructor with id '" + id + "' already exists");
        }
        InstructorImpl instructor = new InstructorImpl(id, name, email);
        repository.addInstructor(instructor);
        log.info("Created instructor {} ({})", id, email);
        return instructor;
    }

    public List<Instructor> all() {
        return repository.findAllInstructors();
    }

    public Instructor find(String id) {
        return repository.findInstructor(id);
    }
}
