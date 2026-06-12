# Contributing

Contributions are welcome.

## Adding a New Rule

1. Create a `.yaml` file in `rules/` following the existing naming convention.
2. Create a corresponding Java test file in `tests/` with:
   - At least one `// ruleid: <rule-id>` annotation for a vulnerable case.
   - At least one `// ok: <rule-id>` annotation for a safe case.
3. Run `semgrep --config rules/ tests/` to verify.
4. Update `README.md` if adding a new rule category.

## Rule Design Guidelines

- Prefer low false-positive rates over high detection rates.
- Use `pattern` with specific method/class names rather than overly generic patterns.
- Include CWE and OWASP metadata.
- Provide clear Chinese + English messages.

## Reporting False Positives

Open an issue with:
- The rule ID
- The code snippet that was incorrectly flagged
- Why it should not be flagged
