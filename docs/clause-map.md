# Clause-to-phase map

State Chart XML (SCXML): State Machine Notation for Control Abstraction, W3C Recommendation 1 September 2015. Pinned copy: `references/REC-scxml-20150901.html`. The errata page, last updated 28 December 2016, lists editorial entries E1 through E7. They do not add a class and do not restore a removed data model. The erratum individual is `scxml:errata`.

Namespace `https://hiltonroscoe.com/ns/gufo/scxml#`. Prefix `scxml`. There is no document class.

## How a construct sits in gUFO

A configuration is a situation (`scxml:Configuration`, `gufo:SituationType`). A transition is an event (`scxml:Transition`, `gufo:EventType`). The run is `scxml:Interpretation`, an event. The document that spells the machine is not that run: the run is disjoint with `gufo:FunctionalComplex`, which is what a document would be, and this ontology does not declare a document class. Executable content is an instruction (`scxml:ExecutableContent`, an abstract individual). It is disjoint with the transition, the run, and the queued message.

A classifying class is a `gufo:Type`. `scxml:State` classifies configurations. `scxml:StateMachine` classifies runs. Neither class is a `gufo:AbstractIndividualType` or a `gufo:ConcreteIndividualType`, and neither is a subclass of the type it classifies. An example state is a type and is not a subclass of the example configuration.

`gufo:categorizes` is not used. The bundled shape on that property requires each instance of the categorizing type to be a subclass of the categorized type. `scxml:classifies` records the classification without that subclass axiom. Its domain is a type that is neither an abstract-individual type nor a concrete-individual type.

A processor is a kind of `gufo:Object`. No finer gUFO class applies. The processor is not the run.

## Editions

An ontology is imported only when the cited edition is the modeled edition and every parent axiom still holds. None of the three candidates pass. Alignment, where used, is `markup:alignsWith` in `ontology/alignment.ttl`. That module does not import the target and does not subclass it.

| Cited by this recommendation | Modeled edition | Repository head | Decision |
|---|---|---|---|
| XML 1.0 (Fifth Edition), November 2008, undated latest-version address | XML 1.0 (Fifth Edition, 26 November 2008) | `gufo-xml1.0` `2ba8a023fdf5cc8d8190048aac59ad362116597b` (`master`; no branch named `main`) | T2. Not an import. The document class also requires exactly one document type, which an SCXML document need not have. An element is a functional complex with exactly one element type. A machine and a state are higher-order types, and a transition is an event. `scxml:StateMachine`, `scxml:State`, and `scxml:Transition` align with the element class. |
| Namespaces in XML 1.0 (Second Edition), August 2006 | Namespaces in XML 1.0 (Third Edition, 8 December 2009) | `gufo-xmlns` `ce63707f3e5e4cc6713523769f969f92a93dafe0` (`master`; no branch named `main`) | T2. Not an import. No owner axiom is false of the absolute SCXML namespace name: a relative reference is allowed, not required. The edition test still fails. `scxml:MachineNamespace` aligns with the namespace-name class. |
| XPath 1.0 is not a normative reference | XPath 1.0, W3C Recommendation 16 November 1999, at `gufo-xpath1.0` `303f3e6d424ffb1a17d046f206333a24f83d9b41` (`master`; no branch named `main`) | same | Not imported. The XPath data model was removed before this Recommendation and published as the Working Group Note of 11 August 2015. That note is a citation with no `cit:modeledBy`. It is not the 1999 recommendation, and it also uses a definition from XPath 2.0. This ontology does not declare an XPath expression class. |

Imported ontologies, pinned in `ci/upstream.lock`:

| Ontology | Import | SHA |
|---|---|---|
| gUFO | spine | bundled with the harness pin |
| gufo-markup | spine | `ac634429519e0faaa2694a15ba7a7b34f2f21e51` (`master`; no branch named `main`) |
| gufo-citation | `ontology/references.ttl` only | `09188169fc5d1fd5596756476b2408605254b265` (`main`) |
| gufo-harness | gate, not an OWL import | `5dcc208cdd1a5a9a20d4139408342d7806c3acdc` (`master`; no branch named `main`) |
| gufo-coverage | vocabulary declared locally; not an OWL import | `19796f63140573fccad9bebe2a8a2bc4ac0a22b3` (`main`) |

## What a cardinality axiom does not say

Clause 3.11 is encoded as `scxml:Configuration` and `scxml:LegalConfiguration`. The cardinality axiom says a legal configuration has at least one active state. The ancestor closure and the exactly-one-child conditions are recursive, and they are not further cardinality axioms. The definition states them.

Clauses 3.13, 4.9, and appendix D are control sequences. OWL 2 DL does not state those sequences. The occurrence is `scxml:Transition`. The run is `scxml:Interpretation`. Appendix D says the algorithm is a guide.

## Leaves

Parents are not leaves: 3, 4, 5, 6, A, B, C, D, D.1, D.2, G, H, I. `D.0` is the unnumbered opening of appendix D. Rationales for recorded leaves are in `ontology/coverage.ttl`.

| Clause | Title | Status | Anchor |
|---|---|---|---|
| 1 | Terminology | recorded | citation or expressivity limit |
| 2 | Overview | encoded | `scxml:ScxmlLanguage` |
| 3.1 | Introduction | recorded | citation or expressivity limit |
| 3.2 | scxml | encoded | `scxml:StateMachine`, `scxml:MachineNamespace`, `scxml:VersionConstraint` |
| 3.3 | state | encoded | `scxml:State`, `scxml:AtomicState`, `scxml:CompoundState` |
| 3.4 | parallel | encoded | `scxml:ParallelState` |
| 3.5 | transition | encoded | `scxml:Transition` |
| 3.6 | initial | encoded | `scxml:InitialMarker` |
| 3.7 | final | encoded | `scxml:FinalState` |
| 3.8 | onentry | encoded | `scxml:OnEntry` |
| 3.9 | onexit | encoded | `scxml:OnExit` |
| 3.10 | history | encoded | `scxml:HistoryMarker`, `scxml:HistoryType` |
| 3.11 | Legal State Configurations and Specifications | encoded | `scxml:Configuration`, `scxml:LegalConfiguration` |
| 3.12 | SCXML Events | encoded | `scxml:QueuedEvent`, `scxml:ErrorEvent` |
| 3.13 | Selecting and Executing Transitions | recorded | expressivity limit |
| 3.14 | IDs | encoded | `scxml:IdConstraint` |
| 4.1 | Introduction | recorded | citation or expressivity limit |
| 4.2 | raise | encoded | `scxml:Raise` |
| 4.3 | if | encoded | `scxml:If` |
| 4.4 | elseif | encoded | `scxml:ElseIf` |
| 4.5 | else | encoded | `scxml:Else` |
| 4.6 | foreach | encoded | `scxml:Foreach` |
| 4.7 | log | encoded | `scxml:Log` |
| 4.8 | Other Executable Content | encoded | `scxml:OtherExecutableContent` |
| 4.9 | Evaluation of Executable Content | recorded | expressivity limit |
| 4.10 | Extensibility of Executable Content | encoded | `scxml:ExtensionConstraint` |
| 5.1 | Introduction | recorded | citation or expressivity limit |
| 5.2 | datamodel | encoded | `scxml:DataModel`, `scxml:NullDataModel`, `scxml:EcmaScriptDataModel` |
| 5.3 | data | encoded | `scxml:DataItem` |
| 5.4 | assign | encoded | `scxml:Assign` |
| 5.5 | donedata | encoded | `scxml:DoneData` |
| 5.6 | content | encoded | `scxml:Payload` |
| 5.7 | param | encoded | `scxml:Param` |
| 5.8 | script | encoded | `scxml:Script` |
| 5.9 | Expressions | encoded | `scxml:Expression`, `scxml:ConditionalExpression`, `scxml:LocationExpression`, `scxml:ValueExpression` |
| 5.10 | System Variables | encoded | `scxml:SystemVariable` |
| 6.1 | Introduction | recorded | citation or expressivity limit |
| 6.2 | send | encoded | `scxml:Send` |
| 6.3 | cancel | encoded | `scxml:Cancel` |
| 6.4 | invoke | encoded | `scxml:Invoke` |
| 6.5 | finalize | encoded | `scxml:Finalize` |
| A.1 | Conforming Documents | encoded | `scxml:DocumentConformance`, `scxml:VersionConstraint`, `scxml:MachineNamespace` |
| A.2 | Conforming Processors | encoded | `scxml:ScxmlProcessor`, `scxml:ProcessorConformance`, `scxml:Interpretation` |
| B.1 | The Null Data Model | encoded | `scxml:NullDataModel`, `scxml:InPredicate` |
| B.2 | The ECMAScript Data Model | encoded | `scxml:EcmaScriptDataModel` |
| C.1 | SCXML Event I/O Processor | encoded | `scxml:ScxmlEventIoProcessor` |
| C.2 | Basic HTTP Event I/O Processor | encoded | `scxml:BasicHttpEventIoProcessor` |
| D.0 | Status of the illustrative algorithm | recorded | expressivity limit |
| D.1.1 | Preliminary definitions | recorded | expressivity limit |
| D.1.2 | Principles and Constraints | recorded | expressivity limit |
| D.2.1 | Datatypes | recorded | expressivity limit |
| D.2.2 | Global variables | recorded | expressivity limit |
| D.2.3 | Predicates | recorded | expressivity limit |
| D.2.4 | Procedures and Functions | recorded | expressivity limit |
| E | Schema | recorded | citation or expressivity limit |
| F | Related Work | recorded | citation |
| G.1 | Language Overview | recorded | example |
| G.2 | Microwave Example | recorded | example |
| G.3 | Microwave Example (Using parallel) | recorded | example |
| G.4 | Calculator Example | recorded | example |
| G.5 | Examples of Invoke and finalize | recorded | example |
| G.6 | Inline Content and Namespaces | recorded | example |
| G.7 | Custom Action Elements | recorded | example |
| H.1 | Registration of MIME media type application/scxml+xml | encoded | `scxml:ScxmlMediaType` |
| H.2 | Fragment Identifiers | recorded | citation |
| I.1 | Normative References | recorded | citation |
| I.2 | Informative References | recorded | citation |
