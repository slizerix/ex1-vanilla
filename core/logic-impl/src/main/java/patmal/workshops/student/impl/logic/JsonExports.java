package patmal.workshops.student.impl.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Person;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Writes the three JSON documents described by the API. Each document is a tree:
 * a nested object never points back at an ancestor, so there are no cycles.
 */
final class JsonExports {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonExports() {
    }

    static void writeInstructors(List<Instructor> instructors, List<Team> teams, File target) {
        ArrayNode array = MAPPER.createArrayNode();
        for (Instructor instructor : instructors) {
            ObjectNode node = person(instructor);
            ArrayNode workshops = node.putArray("workshops");
            for (Workshop workshop : instructor.getWorkshops()) {
                ObjectNode workshopNode = workshopDetails(workshop);
                ArrayNode teamNodes = workshopNode.putArray("teams");
                for (Team team : teams) {
                    if (team.getWorkshop() == workshop) {
                        ObjectNode teamNode = teamNodes.addObject();
                        teamNode.put("id", team.getId());
                        teamNode.put("name", team.getName());
                        ArrayNode students = teamNode.putArray("students");
                        for (Student student : team.getStudents()) {
                            students.add(person(student));
                        }
                    }
                }
                workshops.add(workshopNode);
            }
            array.add(node);
        }
        write(target, array);
    }

    static void writeStudents(List<Student> students, List<Team> teams, File target) {
        ArrayNode array = MAPPER.createArrayNode();
        for (Student student : students) {
            ObjectNode node = person(student);
            Team team = teamOf(student, teams);
            if (team == null) {
                node.putNull("team");
            } else {
                ObjectNode teamNode = node.putObject("team");
                teamNode.put("id", team.getId());
                teamNode.put("name", team.getName());
                ArrayNode studentIds = teamNode.putArray("studentIds");
                for (Student member : team.getStudents()) {
                    studentIds.add(member.getId());
                }
                teamNode.set("workshop", workshopWithInstructor(team.getWorkshop()));
            }
            array.add(node);
        }
        write(target, array);
    }

    static void writeTeams(List<Team> teams, File target) {
        ArrayNode array = MAPPER.createArrayNode();
        for (Team team : teams) {
            ObjectNode node = MAPPER.createObjectNode();
            node.put("id", team.getId());
            node.put("name", team.getName());
            ArrayNode students = node.putArray("students");
            for (Student student : team.getStudents()) {
                students.add(person(student));
            }
            node.set("workshop", workshopWithInstructor(team.getWorkshop()));
            array.add(node);
        }
        write(target, array);
    }

    private static ObjectNode person(Person person) {
        ObjectNode node = MAPPER.createObjectNode();
        node.put("id", person.getId());
        node.put("name", person.getName());
        node.put("email", person.getEmail());
        return node;
    }

    private static ObjectNode workshopDetails(Workshop workshop) {
        ObjectNode node = MAPPER.createObjectNode();
        node.put("id", workshop.getId());
        node.put("name", workshop.getName());
        node.put("description", workshop.getDescription());
        return node;
    }

    private static ObjectNode workshopWithInstructor(Workshop workshop) {
        ObjectNode node = workshopDetails(workshop);
        Instructor instructor = workshop.getInstructor();
        if (instructor == null) {
            node.putNull("instructor");
        } else {
            node.set("instructor", person(instructor));
        }
        return node;
    }

    private static Team teamOf(Student student, List<Team> teams) {
        for (Team team : teams) {
            if (team.getStudents().contains(student)) {
                return team;
            }
        }
        return null;
    }

    private static void write(File target, ArrayNode array) {
        if (target == null) {
            throw new UncheckedIOException(new IOException("Target file is null"));
        }
        try {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(target, array);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
