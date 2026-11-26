# gUFO-SCXML

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/scxml#`. Turtle prefix `scxml`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary.

Pinned edition: State Chart XML (SCXML): State Machine Notation for Control Abstraction, W3C Recommendation 1 September 2015, in `references/REC-scxml-20150901.html`. The gate re-extracts that file and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. The edition test is in `docs/clause-map.md`. The spine imports gUFO, markup, and XML 1.0.

Appendix I.1 cites Extensible Markup Language (XML) 1.0 (Fifth Edition), W3C Recommendation, November 2008, at `http://www.w3.org/TR/xml/`. That is XML 1.0 (Fifth Edition, 26 November 2008). The spine imports `https://hiltonroscoe.com/ns/gufo/xml#`. Namespaces in XML 1.0 is cited as the Second Edition, August 2006. `https://hiltonroscoe.com/ns/gufo/xmlns#` models the Third Edition, 8 December 2009, and is not imported. This recommendation does not cite XPath 1.0. Alignment stays only where a parent axiom is false. `xml1:Element` is a functional complex with exactly one element type, and that axiom is false of a state, a machine, and a transition.

A configuration is a situation. A transition is an event. The run is an event, and the document that spells the machine is not that run. Executable content is an instruction, not the event. `scxml:State` and `scxml:StateMachine` are powertypes. Each is a `gufo:Type` and uses `gufo:categorizes`. The powertype is not a subclass of the base type. `scxml:exampleOff` is a subclass of `scxml:Configuration`. `scxml:exampleMachine` is a subclass of `scxml:Interpretation`. There is no document class.

```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkouts `../gufo-markup` and `../gufo-xml1.0` supply the markup and XML imports.

Definitions in the Turtle are original wording. `scxml:specQuote` is declared and unused.


```
references/                    pinned edition
ontology/foundational.ttl      spine. Imports gUFO, markup, and XML 1.0. No domain class
ontology/machine.ttl           the machine, the run, the transition, the instructions
ontology/alignment.ttl         markup:alignsWith where a parent axiom is false
ontology/references.ttl        citation records. Not in the reasoned graph
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
docs/clause-map.md             clause to phase map, including the edition rows
```

The repository was generated from `gufo-spec-archetype` `3f6325ee09f5019aab52a29f24d89942ff9286a9` with prefix `scxml` and namespace `https://hiltonroscoe.com/ns/gufo/scxml#`. `gufo-harness` is pinned at `5dcc208cdd1a5a9a20d4139408342d7806c3acdc`. `gufo-markup` is pinned at `ac634429519e0faaa2694a15ba7a7b34f2f21e51`. `gufo-xml1.0` is pinned at `2ba8a023fdf5cc8d8190048aac59ad362116597b`. `gufo-coverage` is pinned at `19796f63140573fccad9bebe2a8a2bc4ac0a22b3`. `gufo-citation` is pinned at `09188169fc5d1fd5596756476b2408605254b265`.
