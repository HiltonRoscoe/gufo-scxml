package com.hiltonroscoe.gufo.scxml;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.PublicationTransform;
import com.hiltonroscoe.gufo.harness.gate.ReferenceAudit;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import com.hiltonroscoe.gufo.harness.html.ProvisionExtractor;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The spine declares no domain class.
 * The catalog {@code cq/foundational-cq.ttl} is the question list the gate runs.
 * A pinned edition in {@code references/} is re-extracted and compared with
 * {@code ontology/extracted-manifest.txt} and {@code ontology/provisions.tsv}.
 */
class FoundationalGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/scxml#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String XML = "https://hiltonroscoe.com/ns/gufo/xml#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final Pattern LEAF = Pattern.compile("isLeaf(?:\\s*>)?\\s+true");
    private static final Pattern DOCUMENT_CLASS = Pattern.compile("scxml:Document(?![A-Za-z])");
    private static final ProvisionExtractor.Conformance CONFORMANCE =
            "iso".equals("w3c")
                    ? ProvisionExtractor.Conformance.ISO
                    : ProvisionExtractor.Conformance.RFC_2119;

    @Test
    void spinePassesTheGlobalGate() throws Exception {
        var spine = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"));
        var files = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"),
                ROOT.resolve("ontology/machine.ttl"),
                ROOT.resolve("ontology/machine-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        var recorded = new java.util.ArrayList<>(files);
        recorded.add(ROOT.resolve("ontology/references.ttl"));
        assertEquals(0, PublicationTransform.countSpecQuotes(NS + "specQuote", recorded));
        assertEquals(0, domainClassCount(spine));
        assertTrue(domainClassCount(List.of(ROOT.resolve("ontology/machine.ttl"))) > 0);

        String spineText = Files.readString(ROOT.resolve("ontology/foundational.ttl"), StandardCharsets.UTF_8);
        assertTrue(spineText.contains("@prefix scxml: <https://hiltonroscoe.com/ns/gufo/scxml#> ."),
                "prefix scxml was truncated or replaced");
        assertTrue(spineText.contains("owl:imports <http://purl.org/nemo/gufo#>"));
        assertTrue(spineText.contains("<https://hiltonroscoe.com/ns/gufo/markup#>"));
        assertTrue(spineText.contains("<https://hiltonroscoe.com/ns/gufo/xml#>"));

        for (Path file : recorded) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String iri : List.of(
                    "https://hiltonroscoe.com/ns/gufo/xml11#",
                    "https://hiltonroscoe.com/ns/gufo/xmlns#",
                    "https://hiltonroscoe.com/ns/gufo/xpath10#",
                    "https://hiltonroscoe.com/ns/gufo/xdm#",
                    "https://hiltonroscoe.com/ns/gufo/xpath-functions#",
                    "https://hiltonroscoe.com/ns/gufo/serialization#",
                    "https://hiltonroscoe.com/ns/gufo/grove#")) {
                assertFalse(text.contains("owl:imports <" + iri + ">"), file + " imports " + iri);
            }
            assertFalse(text.contains(NS + "classifies"), file + " keeps scxml:classifies");
            if (!file.getFileName().toString().equals("references.ttl")) {
                assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/citation#>"),
                        file + " imports the citation vocabulary");
            }
            for (String banned : List.of(
                    "xml1:Element a owl:Class",
                    "<https://hiltonroscoe.com/ns/gufo/xml#Element> a owl:Class",
                    "xml1:Document a owl:Class",
                    "<https://hiltonroscoe.com/ns/gufo/xml#Document> a owl:Class",
                    "rdfs:subClassOf xml1:Element",
                    "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml#Element>",
                    "rdfs:subClassOf xml1:Document",
                    "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml#Document>",
                    "rdfs:subClassOf xmlns:NamespaceName",
                    "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xmlns#NamespaceName>",
                    "rdfs:subClassOf xpath:",
                    "rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xpath10#")) {
                assertFalse(text.contains(banned), file + " contains " + banned);
            }
            assertFalse(DOCUMENT_CLASS.matcher(text).find(), file + " declares a document class");
        }
        var editionViolations = ReferenceAudit.check(NS, recorded, List.of());
        assertTrue(editionViolations.isEmpty(), editionViolations.toString());

        Model merged = ModelFactory.createDefaultModel();
        for (Path file : files) {
            merged.read(file.toUri().toString(), "TTL");
        }
        var subClassOf = merged.createProperty("http://www.w3.org/2000/01/rdf-schema#subClassOf");
        var categorizes = merged.createProperty("http://purl.org/nemo/gufo#categorizes");
        assertFalse(merged.contains(
                merged.createResource(NS + "State"),
                subClassOf,
                merged.createResource(NS + "Configuration")));
        assertFalse(merged.contains(
                merged.createResource(NS + "StateMachine"),
                subClassOf,
                merged.createResource(NS + "Interpretation")));
        assertTrue(merged.contains(
                merged.createResource(NS + "exampleOff"),
                subClassOf,
                merged.createResource(NS + "Configuration")));
        assertTrue(merged.contains(
                merged.createResource(NS + "exampleOn"),
                subClassOf,
                merged.createResource(NS + "Configuration")));
        assertTrue(merged.contains(
                merged.createResource(NS + "exampleMachine"),
                subClassOf,
                merged.createResource(NS + "Interpretation")));
        assertTrue(merged.contains(
                merged.createResource(NS + "State"),
                categorizes,
                merged.createResource(NS + "Configuration")));
        assertTrue(merged.contains(
                merged.createResource(NS + "StateMachine"),
                categorizes,
                merged.createResource(NS + "Interpretation")));

        String lock = Files.readString(ROOT.resolve("ci/upstream.lock"), StandardCharsets.UTF_8);
        for (String pin : List.of(
                "gufo-coverage=19796f63140573fccad9bebe2a8a2bc4ac0a22b3",
                "gufo-harness=5dcc208cdd1a5a9a20d4139408342d7806c3acdc",
                "gufo-markup=ac634429519e0faaa2694a15ba7a7b34f2f21e51",
                "gufo-xml1.0=2ba8a023fdf5cc8d8190048aac59ad362116597b",
                "gufo-citation=09188169fc5d1fd5596756476b2408605254b265")) {
            assertTrue(lock.contains(pin), pin);
        }

        for (var relative : List.of(
                "ontology/foundational.ttl",
                "ontology/foundational-abox.ttl",
                "ontology/clauses.ttl",
                "ontology/coverage.ttl",
                "cq/foundational-cq.ttl")) {
            var text = Files.readString(ROOT.resolve(relative), StandardCharsets.UTF_8);
            assertFalse(DOCUMENT_CLASS.matcher(text).find(), relative);
        }
        assertFalse(Files.exists(ROOT.resolve("ontology/smoke-test.ttl")));

        var editions = editionFiles();
        String clauses = Files.readString(ROOT.resolve("ontology/clauses.ttl"), StandardCharsets.UTF_8);
        if (LEAF.matcher(clauses).find()) {
            assertFalse(editions.isEmpty(), "a clause leaf requires a pinned edition in references/");
        }
        String manifest = editionManifest(editions);
        assertEquals(manifest, editionManifest(editions), "re-extracting the pinned edition changed the manifest");
        assertEquals(readIfExists(ROOT.resolve("ontology/extracted-manifest.txt")), manifest,
                "ontology/extracted-manifest.txt");
        String provisions = provisionsTable(editions);
        assertEquals(provisions, provisionsTable(editions), "re-extracting the pinned edition changed the provisions");
        assertEquals(readIfExists(ROOT.resolve("ontology/provisions.tsv")), provisions,
                "ontology/provisions.tsv");

        var catalog = ROOT.resolve("cq/foundational-cq.ttl");
        var cqs = CqCatalog.read(catalog);
        var ids = cqs.stream().map(CqSpec::id).toList();
        assertTrue(ids.contains("imports-gufo"), ids.toString());
        assertTrue(ids.contains("imports-markup"), ids.toString());
        assertTrue(ids.contains("imports-xml"), ids.toString());
        assertTrue(ids.contains("configuration-is-a-situation"), ids.toString());
        assertTrue(ids.contains("transition-is-an-event"), ids.toString());
        assertTrue(ids.contains("document-is-not-the-run"), ids.toString());
        assertTrue(ids.contains("executable-content-is-not-the-transition"), ids.toString());
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = ROOT.resolve("..").resolve("gufo-markup").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        assertTrue(Files.isRegularFile(markup),
                "sibling ontology is required and was not found: " + markup);
        Path xml = ROOT.resolve("..").resolve("gufo-xml1.0").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        assertTrue(Files.isRegularFile(xml),
                "sibling ontology is required and was not found: " + xml);

        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(XML, xml)),
                List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static int domainClassCount(List<Path> files) {
        int count = 0;
        for (Path file : files) {
            Model model = ModelFactory.createDefaultModel();
            model.read(file.toUri().toString(), "TTL");
            ResIterator classes = model.listSubjectsWithProperty(RDF.type, OWL.Class);
            while (classes.hasNext()) {
                var resource = classes.next();
                if (resource.isURIResource() && resource.getURI().startsWith(NS)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static List<Path> editionFiles() throws Exception {
        Path references = ROOT.resolve("references");
        if (!Files.isDirectory(references)) {
            return List.of();
        }
        try (var walk = Files.walk(references)) {
            return walk.filter(Files::isRegularFile)
                    .filter(FoundationalGateTest::isEdition)
                    .sorted()
                    .toList();
        }
    }

    private static boolean isEdition(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".html")
                || name.endsWith(".htm")
                || name.endsWith(".xhtml")
                || name.endsWith(".xml")
                || name.endsWith(".txt");
    }

    private static String editionManifest(List<Path> editions) throws Exception {
        var out = new StringBuilder();
        for (Path file : editions) {
            var manifest = extract(file);
            out.append("FILE ").append(ROOT.relativize(file).toString().replace('\\', '/')).append('\n');
            out.append("SECTIONS\n");
            for (var section : manifest.sections()) {
                out.append(section.id()).append('\t')
                        .append(section.parentId() == null ? "" : section.parentId()).append('\t')
                        .append(oneLine(section.title())).append('\n');
            }
            out.append("PRODUCTIONS\n");
            for (var production : manifest.productions()) {
                out.append(production.id()).append('\t')
                        .append(production.name()).append('\t')
                        .append(production.sectionId()).append('\n');
            }
            out.append("PROVISIONS\n");
            out.append(ProvisionExtractor.requirementsTable(manifest));
        }
        return out.toString();
    }

    private static String provisionsTable(List<Path> editions) throws Exception {
        var out = new StringBuilder();
        for (Path file : editions) {
            out.append(ProvisionExtractor.requirementsTable(extract(file)));
        }
        return out.toString();
    }

    private static ProvisionExtractor.Manifest extract(Path file) throws Exception {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".txt")) {
            return ProvisionExtractor.extractText(text, CONFORMANCE);
        }
        return ProvisionExtractor.extractHtml(text, CONFORMANCE);
    }

    private static String oneLine(String text) {
        return text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    private static String readIfExists(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            return "";
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }
}
