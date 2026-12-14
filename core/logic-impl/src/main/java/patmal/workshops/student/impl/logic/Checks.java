package patmal.workshops.student.impl.logic;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.Logger;

final class Checks {
    private Checks() {
    }

    static void requireId(Logger log, String id) {
        if (id == null || id.isBlank()) {
            reject(log, "Id must not be empty");
        }
    }

    static void requireEmail(Logger log, String email) {
        if (!EmailValidator.getInstance().isValid(email)) {
            reject(log, "Invalid e-mail address: " + email);
        }
    }

    static void reject(Logger log, String message) {
        log.warn("Rejected operation: {}", message);
        throw new IllegalArgumentException(message);
    }
}
