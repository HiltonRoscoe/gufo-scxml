package com.hiltonroscoe.gufo.scxml;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camille text is the Event-B source. The test generates each Rodin save,
 * checks the coverage rows, and walks the concrete machines. The foreach
 * index step stays recorded because the fragment rejects its formula.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String SPINE = "https://hiltonroscoe.com/ns/gufo/scxml#";
    private static final String MACHINE = "https://hiltonroscoe.com/ns/gufo/scxml#machine";
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");
    private static final Pattern GLUE = Pattern.compile("phase=(\\w+)\u21D4(\\w+)=TRUE");
    private static final List<String> SAVES = List.of(
            ".buc", ".bum", ".bpr", ".bps", ".bpo", ".bcm", ".bcc");

    @Test
    void reasonedModulesDoNotNameTheEventBVocabulary() throws Exception {
        for (Path dir : List.of(ROOT.resolve("ontology"), ROOT.resolve("cq"))) {
            try (Stream<Path> paths = Files.walk(dir)) {
                for (Path file : paths.filter(path -> path.toString().endsWith(".ttl")).toList()) {
                    String text = Files.readString(file, StandardCharsets.UTF_8);
                    assertFalse(text.contains(VOCABULARY), file.toString());
                    assertFalse(text.contains("eventb/"), file.toString());
                }
            }
        }
    }

    @Test
    void registriesDoNotImportTheClosure() throws Exception {
        try (Stream<Path> paths = Files.list(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".ttl")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(text.contains("owl:imports <" + VOCABULARY + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + MACHINE + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + SPINE + ">"), file.toString());
                Matcher rationales = RATIONALE.matcher(text);
                assertTrue(rationales.find(), file.toString());
                rationales.reset();
                while (rationales.find()) {
                    assertTrue(rationales.group(1).startsWith("event: "), file + " " + rationales.group(1));
                }
            }
        }
    }

    @Test
    void foreachIndexFormulaIsRejected() throws Exception {
        var index = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment("index \u2254 index+1"));
        assertTrue(index.getMessage().contains("not Event-B text"), index.getMessage());
        var item = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parsePredicate("item=array_name[index]"));
        assertTrue(item.getMessage().contains("not Event-B text"), item.getMessage());

        String recorded = Files.readString(
                ROOT.resolve("eventb/behavioral-coverage.ttl"), StandardCharsets.UTF_8);
        assertTrue(recorded.contains("scxml:EventB-foreach-index a ebcov:EventBCoverage ;"));
        assertTrue(recorded.contains("ebcov:status \"recorded\" ;"));
        assertTrue(recorded.contains("index \u2254 index+1 is not Event-B text"));
        assertTrue(recorded.contains("does not replace that step with a Boolean"));

        try (Stream<Path> paths = Files.walk(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".camille")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                assertFalse(text.contains("+"), file.toString());
                assertFalse(text.contains("["), file.toString());
            }
        }
    }

    @Test
    void concreteMachinesKeepTheGluingInvariant() throws Exception {
        assertNoCommittedSave();
        Path eventb = ROOT.resolve("eventb");
        List<Path> developments;
        try (Stream<Path> paths = Files.list(eventb)) {
            developments = paths.filter(Files::isDirectory).sorted(Comparator.comparing(Path::getFileName)).toList();
        }
        assertEquals(21, developments.size());
        for (Path development : developments) {
            String name = development.getFileName().toString();
            Path project = CamilleProject.generate(development);
            String registry = Files.readString(eventb.resolve(name + "-coverage.ttl"), StandardCharsets.UTF_8);
            Set<String> ids = EventBText.check(project, registry, "scxml:EventB-");
            assertTrue(ids.contains("scxml:EventB-" + name + "-phase"), name);
            assertTrue(ids.contains("scxml:EventB-" + name + "-glue"), name);

            Path concrete = concreteMachine(project);
            Map<String, ElementSpec> elements = components(concrete);
            Matcher glue = GLUE.matcher(elements.get("glue").predicate);
            assertTrue(glue.matches(), elements.get("glue").predicate);
            String gluedPhase = glue.group(1);
            String flag = glue.group(2);
            Walk walk = walk(elements, flag, gluedPhase);
            assertTrue(walk.reachedGlued, name + " never reaches " + gluedPhase);
            if (name.equals("microstep")) {
                assertEquals(Set.of("exited"), walk.successors.get("ready"));
                assertEquals(Set.of("contentDone"), walk.successors.get("exited"));
                assertEquals(Set.of("entered"), walk.successors.get("contentDone"));
                assertFalse(walk.successors.containsKey("entered"));
            }
            if (name.equals("final-halt")) {
                assertFalse(walk.successors.containsKey("halted"), walk.successors.toString());
            }
        }
    }

    private static void assertNoCommittedSave() throws Exception {
        try (Stream<Path> paths = Files.walk(ROOT.resolve("eventb"))) {
            for (Path file : paths.toList()) {
                String filename = file.getFileName().toString();
                for (String extension : SAVES) {
                    assertFalse(filename.endsWith(extension), file.toString());
                }
            }
        }
    }

    private static Path concreteMachine(Path project) throws Exception {
        try (Stream<Path> paths = Files.list(project)) {
            List<Path> machines = paths.filter(path -> path.toString().endsWith(".bum")).toList();
            List<Path> concrete = new ArrayList<>();
            for (Path machine : machines) {
                String text = Files.readString(machine, StandardCharsets.UTF_8);
                if (text.contains("refinesEvent")) {
                    concrete.add(machine);
                }
            }
            assertEquals(1, concrete.size(), project.toString());
            return concrete.get(0);
        }
    }

    private static Walk walk(Map<String, ElementSpec> elements, String flag, String gluedPhase) {
        ElementSpec initialisation = elements.get("INITIALISATION");
        State start = apply(new State("", false), initialisation.actions, flag);
        Set<State> seen = new LinkedHashSet<>();
        Map<String, Set<String>> successors = new LinkedHashMap<>();
        ArrayDeque<State> pending = new ArrayDeque<>();
        pending.add(start);
        boolean reachedGlued = false;
        while (!pending.isEmpty()) {
            State state = pending.remove();
            if (!seen.add(state)) {
                continue;
            }
            assertEquals(gluedPhase.equals(state.phase), state.flag, state.toString());
            reachedGlued |= gluedPhase.equals(state.phase);
            for (Map.Entry<String, ElementSpec> entry : elements.entrySet()) {
                ElementSpec event = entry.getValue();
                if (event.actions.isEmpty() || entry.getKey().equals("INITIALISATION")) {
                    continue;
                }
                if (enabled(event, state)) {
                    State next = apply(state, event.actions, flag);
                    successors.computeIfAbsent(state.phase, key -> new LinkedHashSet<>()).add(next.phase);
                    pending.add(next);
                }
            }
        }
        for (Map.Entry<String, ElementSpec> entry : elements.entrySet()) {
            if (!entry.getValue().actions.isEmpty() && !entry.getKey().equals("INITIALISATION")) {
                assertFalse(entry.getValue().refines.isBlank(), entry.getKey());
            }
        }
        return new Walk(reachedGlued, successors);
    }

    private static boolean enabled(ElementSpec event, State state) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!state.phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static State apply(State state, List<String> actions, String flag) {
        State current = state;
        for (String action : actions) {
            if (action.startsWith("phase \u2254 ")) {
                current = new State(action.substring("phase \u2254 ".length()), current.flag);
            } else if (action.equals(flag + " \u2254 FALSE")) {
                current = new State(current.phase, false);
            } else if (action.equals(flag + " \u2254 TRUE")) {
                current = new State(current.phase, true);
            } else {
                throw new AssertionError("unparsed action " + action);
            }
        }
        return current;
    }

    private static Map<String, ElementSpec> components(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, ElementSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, ElementSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")
                && element.getTagName().endsWith(".invariant")) {
            specs.put(name, new ElementSpec(element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static ElementSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new ElementSpec("", guards, actions, refines);
    }

    private record State(String phase, boolean flag) {
    }

    private record ElementSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }

    private record Walk(boolean reachedGlued, Map<String, Set<String>> successors) {
    }
}
