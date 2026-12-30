# Code Review Rules (Kotlin / Android)

Rules for AI agents reviewing this repository. Be strict, but report only what you can support from the code.

## How to review

- Review the diff against `main` and read enough surrounding code to understand it.
- Do not edit files during a review unless asked. Report findings only.
- Report only problems introduced or made worse by this change.
- Every finding needs a file, line, concrete failure scenario, and suggested fix.
- Follow existing project conventions. Do not demand a new library or architecture.
- If unsure, say so and ask. Do not present guesses as facts.

## Severity

| Level | Meaning | Blocks merge |
|---|---|---|
| P0 | Security hole, data loss, or crash in a main flow | Yes |
| P1 | Real bug, leak, race, or serious design violation | Yes |
| P2 | Maintainability, missing tests, minor performance | Fix or justify |
| P3 | Nit or optional improvement | No |

## 1. Security

- No API keys, tokens, passwords, or keystores in code, resources, or Git history.
- Sensitive data is stored encrypted (Android Keystore), never in plain SharedPreferences or files.
- No tokens or personal data in logs, crash reports, or URLs.
- HTTPS only. No cleartext traffic and no custom code that trusts all certificates.
- Components are `android:exported="false"` unless external access is required and protected.
- Validate data from intents, deep links, and the network.
- SQL and Room queries use bound parameters.
- WebView: JavaScript and file access are off unless needed; no untrusted `addJavascriptInterface`.
- `PendingIntent` uses `FLAG_IMMUTABLE` unless mutability is required.
- Request only necessary permissions and handle denial.
- Release builds are not debuggable and have R8 enabled.
- New dependencies are needed, maintained, and pinned to an exact version.

## 2. Architecture and SOLID

- Layers: UI -> ViewModel -> (use case) -> repository -> data source. No layer skipping.
- ViewModels hold no `Context` of an Activity, `View`, or Fragment reference.
- UI state is immutable and exposed as read-only `StateFlow`; data flows down, events flow up.
- **S:** one class has one reason to change. Flag classes mixing UI, business logic, and data access.
- **O:** extend behavior without editing many unrelated `when` or `if` chains.
- **L:** subtypes honor the contract of their parent; no `NotImplementedError` overrides.
- **I:** interfaces are small; no unused methods forced on implementers.
- **D:** high-level code depends on abstractions; dependencies are injected, not constructed inside.
- Do not add abstraction with no present need. Over-engineering is also a finding.

## 3. Kotlin and Android practices

- No `!!` without a proven invariant.
- No `GlobalScope` or `runBlocking` on the main thread. Use `viewModelScope` or `lifecycleScope`.
- No I/O or heavy work on the main thread; dispatchers are injectable.
- Never swallow `CancellationException`. No empty `catch` blocks.
- Collect flows with lifecycle awareness (`collectAsStateWithLifecycle`, `repeatOnLifecycle`).
- State survives configuration changes and process death where the user would expect it.
- Compose: hoist state, no side effects during composition, correct effect keys, stable keys in lazy lists.
- Close cursors and streams; unregister listeners and receivers.
- Database schema changes include a tested migration.

## 4. Structure and formatting

- Organize by feature, then layer (`feature/login/{ui,domain,data}`), or follow the existing layout.
- Follow Kotlin coding conventions; ktlint or detekt passes if configured.
- One main public class per file; the file name matches it.
- Clear names. `PascalCase` types, `camelCase` members, `UPPER_SNAKE_CASE` constants.
- Flag functions over about 50 lines or files over about 400 lines, and nesting deeper than 3.
- No duplicated logic, dead code, unused imports, commented-out code, or unexplained magic numbers.

## 5. Error messages and UI text

- All user-facing text is in `strings.xml`; use `plurals` and placeholders, not concatenation.
- One language and tone per locale, matching the existing app.
- An error says what happened and what the user can do next.
- Never show stack traces, exception messages, status codes, or internal names to users.
- Do not blame the user. Keep sentences short.
- Buttons use clear verbs ("Coba lagi", "Simpan"), not only "OK".
- Every network screen handles loading, empty, error, and offline states, with retry.
- Developer logs are specific and free of sensitive data.

Example:

- Bad: `Error: java.net.UnknownHostException`
- Good: `Tidak ada koneksi internet. Periksa jaringan lalu coba lagi.`

## 6. Testing, performance, accessibility

- New logic and bug fixes have tests covering success, failure, and edge cases.
- Tests are deterministic: no real network and no arbitrary sleeps.
- No work in loops or recomposition that should be cached; large lists are lazy or paged.
- Images and icons have `contentDescription` (null if decorative).
- Touch targets are at least 48dp; text uses `sp`; contrast is readable in light and dark themes.

## 7. Change hygiene

- The PR has one purpose and at most 500 changed lines, excluding generated files and assets.
- It follows `GIT_GUIDELINES.md`.
- Build, unit tests, and lint pass. If you did not run them, say so.

## Report format

```
## Summary
Verdict: APPROVE | REQUEST CHANGES
P0: n, P1: n, P2: n, P3: n
Checks run: <commands and results, or "not run">

## Findings
### [P1] Short title
File: path/File.kt:42
Problem: ...
Impact: ...
Fix: ...
```

Order findings by severity. Any P0 or P1 means REQUEST CHANGES. If there are no findings, say so and do not invent any.
