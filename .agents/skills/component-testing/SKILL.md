---

name: component-testing
description: Use this skill when establishing, evaluating, or growing a component test framework for a microservice, or when writing, reviewing, or refactoring individual component tests. This includes behavior-driven or acceptance-style scenarios (for example Gherkin/Cucumber features, step definitions, and black-box API or functional tests). It focuses on technology-independent principles for testing a component through its public behavior and expressing that behavior as understandable business scenarios.
---

# Component testing for microservices

## Purpose

Component tests exercise a microservice as a black box through its public interfaces. They give the team a shared, durable view of what the component is expected to do, while allowing its internal implementation to change.

Treat the scenarios as more than a regression suite: they should help developers, business people, new team members, and AI-assisted contributors talk about functionality in terms the business recognizes. The framework should make it easier to add meaningful scenarios over time and help the team keep a solid grip on application behavior as implementation work accelerates.

## Before you start

This skill is deliberately project-independent. Before applying it, look for the project's own testing guidance (for example a test README, contributing guide, or a project-specific testing skill) and existing scenarios, step definitions, data builders, and defaults. Follow those conventions where they exist; use the principles below to fill gaps and to evaluate them.

## What belongs in a component test

Decide per behavior whether it belongs here or in another kind of test:

- **Component test:** behavior observable through the public boundary — request and response contracts, business rules, validation and error responses, effects across business entities, and published events or messages that are part of the contract.
- **Lower-level or technical test:** concerns not observable through the public contract — locking and concurrency mechanics, serialization details, cleanup jobs, direct assertions on storage, internal retries, or framework wiring.

A test that uses technical means to arrange its data is not automatically a technical test; judge it by what it asserts. Conversely, do not stretch component tests to reach internals just because the infrastructure is available.

Unit tests can cover all detailed examples of a rule, but at least one component scenario should exercise the surrounding functionality unless that functionality genuinely fits within a single unit. HTTP mapping, persistence, and event publication involve a surrounding flow. Existing component scenarios can supply this coverage, so a story may need only new unit tests when that flow is already covered. For HTTP mapping, exercise as much of the object as practical; when a story adds fields, ensure a component scenario supplies and checks them rather than merely calling the same endpoint.

## Principles

- **Describe behavior, not internals.** Exercise the component through its public boundary and assert outcomes that a caller or business user can observe. For setup, choose the easiest practical approach: direct database inserts are acceptable when simple and unlikely to become unrealistic or costly to maintain. Keep implementation details out of scenario wording. Internal control hooks are exceptions for controlling the test environment, as described for background work below.
- **Make the behavior concrete with examples.** Abstract wording must not hide what actually happens. A reader should be able to tell from the scenario alone which input goes in and which outcome comes out, without opening step definitions or defaults. Follow specification by example: use specific, realistic values (amounts, dates, quantities, statuses) for the data that drives the rule, and show the expected result as a specific value too. Choose examples that explain the rule, such as values just below, on, and above a boundary, and use an examples table when one rule needs several cases. Values that do not affect the behavior can stay hidden in defaults.
- **Give each test its own data.** A scenario should create or arrange the data it needs, so it remains understandable, repeatable, and independent of execution order and neighboring tests. Generate unique, valid identifiers rather than hand-writing them, especially when identifiers carry check digits or format rules.
- **Use shared defaults sparingly.** Data that is genuinely common and is not changed by scenarios can live in a generic default setup. This can make scenarios shorter and easier to read, but the trade-off is that the data becomes less visible to readers. Keep defaults minimal, stable, read-only, and clearly documented; put scenario-specific or mutable data in the scenario itself.
- **Build reusable, flexible building blocks.** Prefer common setup and action steps that accept meaningful parameters and can serve multiple scenarios. Grow these from real scenario needs, so adding coverage becomes easier without turning the framework into an opaque collection of special cases. Make building blocks reject unknown or misspelled parameters loudly, and distinguish "leave this value unchanged" from "explicitly clear this value".
- **Keep scenarios independent.** Make each scenario safe to run alone, repeatedly, and in parallel by default. Avoid shared mutable state and hidden dependencies between scenarios. Scope mutations to identifiers the scenario owns, and never assert on counts or lists that other scenarios can add to — filter on your own data.
- **Keep the context realistic and controllable.** Exercise the component in a production-representative context where practical, while keeping the environment manageable and predictable. Use real infrastructure that is part of the component boundary when appropriate, and prefer controlled fakes for external services. Starting another microservice is generally discouraged because it makes maintenance and stable scenarios harder; consider it only when the production realism justifies that cost. A real dependency does not change the black-box approach to the component under test. Component tests end at external interfaces: assertions against a fake do not prove that the real services work together. Use end-to-end coverage where important interactions require that confidence.
- **Treat time as input.** Prefer dates and periods supplied through the public interface when they are sufficient to exercise the rule. Do not introduce clock manipulation before a behavior needs it; keep ordinary scenarios parallel. When current time such as "today" must be controlled, use explicit Gherkin steps specifying the datetime and timezone. Run scenarios that manipulate the application clock sequentially in a separate application context, isolated from the parallel suite, and establish the required time independently for each scenario.
- **Assert on asynchronous outcomes deliberately.** When the component publishes events or becomes consistent eventually, wait for the expected outcome with a bounded timeout instead of fixed sleeps, match only messages or records that belong to the scenario, and fail with a message that shows what was received.
- **Trigger background work from the test, not from a timer.** Disable schedules in the test context and let the test start scheduled work itself. Calling an internal bean or equivalent control hook is an acceptable exception to public-boundary interaction when needed to control the application. If one execution should produce the outcome, trigger once and await that outcome with a bounded timeout. Only repeat the trigger inside the bounded wait when deliberately simulating successive scheduled executions; repeated invocations must not conceal a failure to complete work in one execution. If concurrent triggers are unsafe, guard them with one lock shared by all steps.
- **Separate scenarios in shared fakes by their data, not by resetting the fakes.** Fakes of external systems are shared by all scenarios running in parallel, so resetting one between scenarios breaks the others. Instead:
    - Give each fake a harmless default answer, such as an empty list or a plain success. Stable global configuration can also be a default, even without a scenario-owned identifier, as long as scenarios do not need to mutate or reset it.
    - When a scenario depends on an external response for its business logic, register a specific answer with meaningful request matchers, scoped to an identifier the scenario owns (for example its generated customer or connection ID), and give it priority over the default. Other scenarios must not match it. Verify specific outgoing values when they matter to the behavior, such as the date sent to an external service; verifying every mock interaction is not a blanket requirement.
    - When a fake records what the component sent (messages, requests), store each recording under that same scenario-owned identifier. A scenario then reads only its own recordings, without filtering afterwards.
    - Only copy real rules of the external system into a fake (for example filtering results by date) when a scenario depends on them. Enable that behavior just for those scenarios, and note in the fake where the rules come from, so they can be checked when the real system changes.
- **Make setup fail fast.** A failed setup step should fail the scenario where it happens, not several steps later at an unrelated assertion. Know whether your test client throws on error responses; if it does not, have setup steps verify their own success.
- **Assert with intent.** Most scenarios should check the outcomes relevant to their behavior rather than repeat a complete response or state dump. If a scenario changes two fields, check those two. For large JSON responses, consider an additional scenario with the complete expected response written out explicitly. Accept that this optional check is more brittle in exchange for catching unexpected contract changes; it is not required for every business area and does not replace dedicated contract tests.
- **Do not cement uncertain behavior.** When the correct business behavior is unclear or contradicted elsewhere, record the open question instead of locking in today's implementation. Write the scenario against confirmed behavior. When a scenario reveals a known bug, assert the correct behavior rather than the bug. Keep CI passing by explicitly disabling the affected scenario, or using the project's equivalent known-failure mechanism, with a required linked bug and reason. Disabled scenarios are not active coverage.
- **Validate with business people regularly.** Scenarios should describe meaningful behavior in terminology the business recognizes. Use reviews to uncover complexity and clarify shared understanding, not just to approve test syntax.

## Describing behavior: an example

Implementation-focused (avoid):

```gherkin
Scenario: POST returns 422
  Given a document is inserted into the customers collection with status "BLOCKED"
  When a POST is sent to /orders with body order.json
  Then the response status is 422
  And the orders table has 0 rows
```

Behavior-focused but vague (avoid):

```gherkin
Scenario: A large order gets a discount
  Given a customer with a large order
  When the customer places the order
  Then the order gets a discount
```

This hides the rule: the reader cannot tell what counts as "large" or how big the discount is, so the scenario cannot be checked against the specification or discussed with the business.

Behavior-focused and concrete (prefer):

```gherkin
Scenario: An order of 100 euro or more gets a 10% discount
  Given a customer with an order of 120.00 euro
  When the customer places the order
  Then the order total is 108.00 euro
```

The rule written out with examples, including its boundary:

```gherkin
Scenario Outline: Orders of 100 euro or more get a 10% discount
  Given a customer with an order of <amount> euro
  When the customer places the order
  Then the order total is <total> euro

  Examples:
    | amount | total  | note                     |
    | 99.99  | 99.99  | just below the threshold |
    | 100.00 | 90.00  | on the threshold         |
    | 250.00 | 225.00 | well above the threshold |
```

The preferred versions name the business rule, hide storage and transport details inside reusable steps, and use specific values, so a reader can see exactly what goes in and what comes out. The same applies to error scenarios: "Given a customer whose account was blocked on 2024-03-01" followed by "Then the order is rejected with reason CUSTOMER_BLOCKED" says more than "Given a blocked customer" followed by "Then the order is rejected".

## A practical workflow

1. **Understand the component.** Identify its public interfaces, responsibilities, important business concepts, and interactions with external systems. Find existing scenarios, project testing guidance, and framework capabilities before adding new ones.
2. **Classify the behavior.** Decide which behaviors belong in component tests and which belong in lower-level tests. Reuse existing coverage where it exercises the required flow; unit coverage alone does not replace a component scenario for functionality that spans collaborators.
3. **Set up the test context.** Choose a realistic but controllable way to exercise the component. Establish isolation, scenario-owned data, and any small set of stable defaults. Make the boundary between the component and external systems explicit, and decide up front how time and asynchronous outputs are handled.
4. **Create the first building blocks.** Start with the shared setup, action, and outcome steps needed by the first real scenarios. Give them business-meaningful parameters, make them fail fast, and generalize them when repeated needs emerge rather than speculating about every future case.
5. **Write scenarios by business intent.** Cover successful behavior and validation or error behavior, keeping error scenarios separate from success flows. Keep assertions focused; consider an optional complete JSON response check for large responses. When extending HTTP mapping, ensure a component scenario supplies and checks the new fields, while unit tests cover detailed variations.
6. **Surface open questions.** While writing, list unclear terms, ambiguous rules, and behavior that seems wrong. As an AI-assisted contributor, report these to the user as explicit questions instead of resolving them by guessing, and leave affected scenarios unwritten or marked as pending until answered.
7. **Review the scenarios with business people.** Check that the examples are plausible, clear, and expressed in familiar terms. Discuss confusing or complex business logic and revise the scenarios to reflect the agreed understanding.
8. **Grow from real gaps.** Add scenarios and reusable building blocks as the team discovers missing coverage. Keep the framework easy to extend, and revisit defaults, terminology, and business alignment as it grows.

## Quality checks

Before treating a scenario as useful coverage, check:

- Does the scenario cover a public behavior or integration risk, with existing coverage reused where sufficient and detailed variations kept at the appropriate level?
- Can a reader understand the business behavior without knowing the component's implementation?
- Can a reader tell exactly what happens from the scenario alone, because the values that drive the rule and the expected outcome are written out as specific examples, including relevant boundaries?
- Is its required data visible in the scenario, or is any hidden default stable, unchanged, minimal, and documented?
- Can it run alone, repeatedly, and in parallel without shared mutations or execution-order dependencies, or, for manipulated time, sequentially in a separate application context with an explicit datetime and timezone?
- Does a failing setup step fail the scenario immediately and clearly?
- Are asynchronous outcomes awaited with a bounded timeout and filtered to the scenario's own data?
- Is scheduled background work triggered deliberately by the test, with a single invocation or repeated scheduling chosen according to the behavior being verified?
- Are scenario-specific fake answers and recordings isolated by owned identifiers, with stable harmless defaults and assertions on outgoing values where relevant?
- Do its steps express reusable actions and outcomes rather than one-off mechanics?
- Are assertions focused on the behavior, with any optional complete JSON response check providing enough contract protection to justify its brittleness?
- Does it assert confirmed business behavior, record open questions, and require a linked bug and reason for any disabled known-bug scenario?
- Have business people had regular opportunities to confirm that its terminology and behavior make sense?
