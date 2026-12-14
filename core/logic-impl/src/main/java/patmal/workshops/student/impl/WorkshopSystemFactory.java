package patmal.workshops.student.impl;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;

/**
 * Starts a new Spring container and returns its {@link WorkshopSystem} bean.
 * Each call is a separate container, so the systems do not share data.
 */
public final class WorkshopSystemFactory {
    private WorkshopSystemFactory() {
    }

    public static WorkshopSystem create() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(WorkshopConfiguration.class);
        return context.getBean(WorkshopSystem.class);
    }
}
