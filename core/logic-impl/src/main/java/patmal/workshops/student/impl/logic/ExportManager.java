package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;

import java.io.File;

@Component
public class ExportManager {
    private static final Logger log = LogManager.getLogger(ExportManager.class);

    private final WorkshopRepository repository;

    @Autowired
    public ExportManager(WorkshopRepository repository) {
        this.repository = repository;
        log.info("Created export manager");
    }

    public void exportInstructors(File target) {
        JsonExports.writeInstructors(repository.findAllInstructors(), repository.findAllTeams(), target);
    }

    public void exportStudents(File target) {
        JsonExports.writeStudents(repository.findAllStudents(), repository.findAllTeams(), target);
    }

    public void exportTeams(File target) {
        JsonExports.writeTeams(repository.findAllTeams(), target);
    }
}
