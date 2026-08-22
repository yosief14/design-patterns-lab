# Standalone design-patterns lab

Build a brand-new workshop repo at `~/Projects/design-patterns-lab`. It is a separate architecture from the gematik space-mission workshop, which stays untouched. Learners identify pattern roles first, then implement; visible workshop tests verify structure and behavior.

## Status

- [ ] Create this standalone repo with no code, packages, or Maven coords shared with `design-patterns-workshop`
- [ ] Prototype Factory Method as an isolated exercise: scenario README, method contract, blank Mermaid UML, no starter class hierarchy
- [ ] Check the learner Mermaid class diagram for expected types and relationships, with targeted feedback
- [ ] Add visible architecture + behavior tests that may name expected types and the class diagram
- [ ] After the Factory Method slice feels right, apply the same 5-step template to later patterns in this new repo only

## Separate architecture (hard constraint)

This is **not** a refactor of `~/.leetcode/leetcode-submissions/design-patterns-workshop`. That project stays as-is: no edits, no copied packages, no shared `Planet` domain, no gematik `groupId`, no `example()` / `todo()` test style.

What the old workshop does that this one must not reuse:

- One coupled space-mission Maven app with all 19 patterns pre-implemented
- Shared types across patterns (`Planet`, `Orbiter`, `Lander`)
- Teaching via reading finished code, then extending a disabled todo
- Comment-only todos with no built-in assertions

What the new architecture is instead:

- One isolated exercise per pattern (start with Factory Method only)
- Each exercise has its own scenario (Refactoring Guru style), not a shared narrative domain
- Learner creates the class hierarchy; the repo ships contracts and checks, not implementations
- Built-in tests that the learner can read and run (learner-authored TDD tests are out of scope for now)
- Structure identification is a first-class step before coding

Suggested layout:

```
~/Projects/design-patterns-lab/
  README.md
  factory-method/
    README.md              # scenario + method contract
    structure.mmd          # learner UML class diagram (Mermaid)
    src/main/java/         # empty until the learner creates types
    src/test/java/         # visible architecture + behavior tests
  solutions/               # instructor-only, not the learner starting point
```

## Recommendation for structure identification

Use **a learner-drawn UML class diagram, then visible workshop tests**, in that order. Do not also require a YAML role worksheet, and do not pre-create `Product` / `Creator` stubs.

The old workshop already implements the hierarchy (`Lander.java`, `ShapeFactoryDemo.java`). That skips the skill this lab is for: noticing that Factory Method is four collaborating types, not one `Factory.create()` switch.

Architecture tests after coding are too late. Learners will invent a simple `if/else` factory, fail a mysterious ArchUnit check, and never do the identification step. A worksheet-only quiz can be parroted without mapping roles onto the scenario (`Button` vs `WindowsDialog`).

```mermaid
flowchart TD
  scenario[Scenario README]
  methods[Required methods contract]
  structure[Draw UML class diagram]
  check[Check types and relationships]
  implement[Create classes and implement]
  arch[Architecture tests]
  behavior[Behavior tests]
  scenario --> methods --> structure --> check
  check -->|incorrect| structure
  check -->|correct| implement
  implement --> arch --> behavior
```

## Phase A — learner UML (before any pattern classes)

After the scenario and required methods, the learner draws a **Mermaid class diagram** in `structure.mmd`. This replaces `structure.yaml`. UML is the right artifact here: Factory Method is a set of types and relationships (inheritance plus "creates"), which a class diagram shows better than a list of role names.

Keep notation light. Require only:

- Class / interface boxes using the names the tests import (`Button`, `WindowsButton`, `Dialog`, `WindowsDialog`, `WebDialog`)
- Inheritance (`<|--` / `--|>`)
- Creation / dependency from creator to product

Do **not** require visibility, fields, or every method. Do **not** ship a starter diagram with `Product` / `Creator` already boxed.

Example of an accepted diagram (instructor `solutions/` only):

```mermaid
classDiagram
  Button <|-- WindowsButton
  Button <|-- HtmlButton
  Dialog <|-- WindowsDialog
  Dialog <|-- WebDialog
  Dialog ..> Button : creates
  WindowsDialog ..> WindowsButton
  WebDialog ..> HtmlButton
```

A checker parses the Mermaid for those types and relationships. Missing the creator hierarchy or the "creates" link gets targeted feedback. After two failed checks, optionally unlock a hint diagram with GoF role labels.

Mermaid over PlantUML or paper: it lives in the repo, previews in the IDE, and is easy to parse. No extra drawing tool.

## Phase B — implement, then visible tests

Once the map is accepted, they create those classes from scratch. No starter hierarchy.

Tests live in normal `src/test/java/` and are meant to be read. **It is fine if opening a test reveals the class diagram** (`Dialog`, `WindowsDialog`, `Button`, `WindowsButton`, and so on). That also lets tests compile against real types instead of a leak-proof client API.

Two test layers:

1. **Architecture:** assert the expected relationships (product interface, concrete products, creator with factory method, concrete creators). Direct type references are allowed.
2. **Behavior:** call the methods from the scenario contract (`render()`, `createButton()`, `onClick()`, etc.) on those types.

The project may not compile until the learner creates the types the tests import. That is acceptable.

Do not add a `learner/` test folder or optional TDD scaffolding in this slice. That can be revisited later.

The UML still comes first so they try to name the types and relationships before peeking at tests. Tests are a hint if they get stuck, not a secret.

## How this treats step 2 (required methods)

The scenario README lists the required methods. It may also name the expected types, since the tests will.

Still do **not** pre-create empty `abstract class Dialog { abstract Button createButton(); }` in `src/main/java`. The learner writes those files. Giving the diagram away in a test is different from shipping the hierarchy already stubbed.

## Why not the other options as the primary design

- **Worksheet only:** they can name Product/Creator correctly and still implement a static factory.
- **Architecture tests only:** identification never happens as its own step; failures feel like gotchas; Java tests also struggle if expected types do not exist yet.
- **Pre-scaffolded types:** fastest to write, weakest for learning. Keep those only in a `solutions/` tree or a solutions branch.

## Prototype first, then scale

Leave `~/.leetcode/leetcode-submissions/design-patterns-workshop` untouched. Build Factory Method in this repo until the 5-step flow feels right, then add more patterns as sibling exercise modules.

First slice:

- Scenario modeled on [Refactoring Guru Factory Method](https://refactoring.guru/design-patterns/factory-method) (cross-platform dialog / button)
- Files: `README.md` (scenario + method contract), `structure.mmd` + checker, empty `src/main/java`, visible workshop tests, instructor `solutions/`
- Own Maven coordinates (not `de.gematik.workshop.msu`)

A `workshop` CLI that prints the scenario, runs the structure check, then runs tests is a later convenience, not a requirement to validate the pedagogy.

## Open questions for grilling

- Should the structure checker block implementation, or only give feedback?
- How strict should Mermaid parsing be (exact class names vs. equivalent diagrams)?
- Should `solutions/` live in-repo or on a separate branch?
- After Factory Method, which pattern is the second slice?
