package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.List;

@Component
public class WorkshopManager {
    private static final Logger log = LogManager.getLogger(WorkshopManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public WorkshopManager(WorkshopRepository repository) {
        this.repository = repository;
        log.info("Created workshop manager");
    }

    public Workshop create(String name, String description) {
        WorkshopImpl workshop = repository.addWorkshop(name, description);
        log.info("Created workshop {} ({})", workshop.getId(), name);
        return workshop;
    }

    public void associate(Instructor instructor, Workshop workshop) {
        InstructorImpl knownInstructor = resolveInstructor(instructor);
        WorkshopImpl knownWorkshop = resolveWorkshop(workshop);
        if (knownWorkshop.getInstructor() == knownInstructor) {
            return;
        }
        repository.associate(knownInstructor, knownWorkshop);
        log.info("Associated workshop {} with instructor {}", knownWorkshop.getId(), knownInstructor.getId());
    }

    public List<Workshop> all() {
        return repository.findAllWorkshops();
    }

    public Workshop find(Integer id) {
        return repository.findWorkshop(id);
    }

    InstructorImpl resolveInstructor(Instructor instructor) {
        if (instructor == null) {
            Checks.reject(log, "Instructor must not be null");
        }
        InstructorImpl known = repository.findInstructor(instructor.getId());
        if (known == null) {
            Checks.reject(log, "Unknown instructor '" + instructor.getId() + "'");
        }
        return known;
    }

    WorkshopImpl resolveWorkshop(Workshop workshop) {
        if (workshop == null) {
            Checks.reject(log, "Workshop must not be null");
        }
        WorkshopImpl known = repository.findWorkshop(workshop.getId());
        if (known == null) {
            Checks.reject(log, "Unknown workshop '" + workshop.getId() + "'");
        }
        return known;
    }
}
