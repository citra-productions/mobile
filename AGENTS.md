# Agent guide — CitraPoint Android

These rules apply to `code/mobile`. They add to the workspace rules in the
project hub; they do not replace them.

## Commands

The Gradle wrapper is not executable in this checkout. Always run:

```bash
bash ./gradlew :app:testDebugUnitTest
bash ./gradlew :app:compileDebugKotlin
bash ./gradlew :app:lintDebug
bash ./gradlew :app:assembleDebug
```

## Architecture

- Follow unidirectional data flow. Split each screen into two composables:
  - `<Feature>Route`: stateful. Collects `StateFlow` with
    `collectAsStateWithLifecycle()`, owns navigation callbacks and one-off
    effects.
  - `<Feature>Content`: stateless. Accepts an immutable `UiState` and an
    `onEvent: (UiEvent) -> Unit`. It must not receive a `ViewModel`, a
    repository, or the application context.
- Keep feature state in a dedicated `@Immutable` data class. Mark model data
  classes `@Immutable` only when every property is immutable.
- Give every `LazyColumn` and `LazyRow` a stable `key`. Use the item id, not
  the index, except for fixed skeleton placeholders.
- Route owns paging, filter reset, and clamping. Content owns transient UI such
  as scroll position.

## Test tags

- Give every interactive element, dynamic text output, and state container a
  tag in the form `feature_element_role`, for example
  `catalog_next_button`, `catalog_page_indicator`, `home_category_card`.
- Add tags through `Modifier.testTag(...)`. Never select elements in tests by
  visible copy or screen coordinates.
- The app root enables `testTagsAsResourceId`, so Maestro can use the same tag
  as an `id` selector.
- When adding a screen, tag at least: its root, each list item, the primary
  action, pagination controls, and loading, empty, and error containers.

## Testing tiers

**Tier 1: state and logic (every logic change).**
Test view models, reducers, repository, and paging helpers in `src/test/` with
JUnit and `kotlinx-coroutines-test`. Run the affected package:

```bash
bash ./gradlew :app:testDebugUnitTest --tests "com.citraproductions.citrapoint.data.*"
```

**Tier 2: Compose screen tests on the JVM (every UI change).**
Use `createComposeRule()` with Robolectric in `src/test/` and render
`<Feature>Content` directly with fake state. Cover loading, empty, error, and
success, plus one interaction per control. No network, no emulator, no `adb`.

**Tier 3: end-to-end (finished flows only).**
Use Maestro flows in `.maestro/`, selected by `testTag` ids. Prefer
`extendedWaitUntil` over fixed sleeps. Run a flow only after the JVM tiers
pass, and only for navigation, permissions, deep links, or OS integration.
When a flow fails, capture the failing step, fix it, and rerun the flow.

Do not use `adb shell uiautomator dump`, coordinate taps, or raw XML dumps to
verify UI. For interactive exploration or a crash that a flow cannot explain,
use Mobile MCP (`mobile-next/mobile-mcp`) for accessibility snapshots and
screenshots, then encode the reproduction as a Maestro flow.

## Guardrails

- Never use `Thread.sleep()` or `delay()` in tests. Use
  `composeTestRule.waitUntil { ... }`, `waitForIdle()`, or virtual time with
  `advanceUntilIdle()`.
- Keep diffs scoped to the requested feature. Do not refactor unrelated
  screens while adding a tag or a test.
- Before reporting a task as done, run the relevant unit tests, then
  `:app:compileDebugKotlin`, and `:app:lintDebug` when a manifest, resource,
  or UI contract changed.
- `local/` is excluded from Git. Never commit APKs, keystores, screenshots, or
  report drafts from it.
