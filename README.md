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
eventb/                        Camille refinements and coverage rows
```

## Event-B

Camille text under `eventb/` is the behavioral source. The Rodin job translates it and discharges the proof obligations. A Rodin save is not committed. The machine module does not import the Event-B coverage vocabulary.

The closure has transitions, so the developments are machines. Each concrete machine repeats the abstract guards and adds a flag. The gluing invariant is `phase=<after> ⇔ <flag>=TRUE`.

`eventb/microstep/` is the clause 3.13 order: exit, then executable content, then entry. `eventb/final-halt/` stops the run when a top-level final was entered, and a transition stays disabled after that halt. `eventb/startup/` places the initial configuration. `eventb/eventless/` takes an eventless transition when NULL enables one. `eventb/queue-select/` removes a queued event only when that eventless set is empty, and removes an external event only after the macrostep. NULL is not a queued event.

`eventb/block-error/` stops the rest of a block when an element raises an error. `eventb/history-restore/` replaces a history marker by the deep or the shallow stored configuration, and by no other depth. `eventb/invoke-after/` starts invoke only after the macrostep. `eventb/cancel-invoke/` cancels an ongoing invocation while its state is exited. `eventb/done-event/` queues `done.state.id` for a final child of a compound state, and for a parallel state whose children are all final.

`eventb/data-binding/` assigns an initial value at initialization when binding is early, and on first entry before onentry when binding is late. `eventb/event-bind/` leaves `_event` unbound at startup and binds it when an event is taken from a queue. `eventb/session-vars/` binds `_sessionid`, `_name`, and `_ioprocessors` at load. `eventb/system-write/` rejects a write of a system variable. `eventb/load-id/` generates an omitted identifier at load. `eventb/send-id/` generates a send identifier and an invoke identifier when that element is executed. `eventb/send-target/` delivers a send to the internal queue, to an external queue, or queues `error.communication` when the session is missing. `eventb/raise-queue/` leaves a raised event unprocessed until the current block has finished. `eventb/extension-stable/` finishes platform content without taking a transition. `eventb/foreach-copy/` iterates a shallow copy. `eventb/foreach-declare/` declares a missing item or index.

The foreach index step is recorded. The sentence is: start at the first item and proceed to the last. The family's Event-B fragment rejects `index ≔ index+1` and `item = array_name[index]`. The row does not replace that step with a Boolean. The copy machine and the declaration machine do not step the index.

A legal configuration, the exit set, the entry set, the optimal transition set, document order inside a block, and document order of invoke handlers are shapes. History type, the event types, the instructions, the namespace name, and the expression kinds stay classifications. An ill-formed expression may be rejected at load or at evaluation, and the edition does not choose. A platform may suffix an automatic event name. Foreign executable behavior, `_x`, session accessibility, the optional HTTP processor, and an unending macrostep are unresolved. Appendix D is informative. ECMAScript objects, XPath, and namespace prefix binding are not in the closure. The XML parse is the imported XML 1.0 parse and is not restated.

The repository was generated from `gufo-spec-archetype` `3f6325ee09f5019aab52a29f24d89942ff9286a9` with prefix `scxml` and namespace `https://hiltonroscoe.com/ns/gufo/scxml#`. `gufo-harness` is pinned at `5dcc208cdd1a5a9a20d4139408342d7806c3acdc`. `gufo-markup` is pinned at `ac634429519e0faaa2694a15ba7a7b34f2f21e51`. `gufo-xml1.0` is pinned at `2ba8a023fdf5cc8d8190048aac59ad362116597b`. `gufo-coverage` is pinned at `19796f63140573fccad9bebe2a8a2bc4ac0a22b3`. `gufo-citation` is pinned at `09188169fc5d1fd5596756476b2408605254b265`.
