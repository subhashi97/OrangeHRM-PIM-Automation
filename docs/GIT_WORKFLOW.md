# Git Workflow for the QA Automation Repository

Use the designated QA GitHub repository. Never push directly to `main`.

## Branches

| Branch | Purpose |
|---|---|
| `main` | Always runnable; protected; changes arrive only through reviewed pull requests |
| `feature/<module>-<short-description>` | New tests / page objects, e.g. `feature/pim-add-employee`, `feature/pim-custom-fields` |
| `fix/<short-description>` | Locator or test fixes, e.g. `fix/employee-list-search-locator` |
| `docs/<short-description>` | Documentation only |

Suggested order of work (one pull request each, kept small):

1. `feature/framework-setup` — pom, config, driver, base classes, utils, reporting
2. `feature/login-logout` — login + logout pages and tests
3. `feature/pim-add-employee`
4. `feature/pim-employee-list`
5. `feature/pim-reports`
6. `feature/pim-custom-fields`
7. `docs/test-plan-and-cases`, `feature/ci-pipeline`

## First-time setup

```bash
git clone <QA-repo-url>
cd <repo>
git checkout -b feature/framework-setup
# copy / create the project files, then:
git add pom.xml src docs README.md .gitignore .github
git commit -m "feat(framework): add Maven project with driver factory, base page and utils"
git push -u origin feature/framework-setup
```

Then open a pull request into `main` on GitHub.

## Daily flow

```bash
git checkout main && git pull
git checkout -b feature/pim-add-employee
# ...work, run the smoke suite...
git add -p                     # review what you stage
git commit -m "test(pim): add employee boundary and validation tests"
git push -u origin feature/pim-add-employee
```

## Commit messages

Format: `<type>(<scope>): <what and why, imperative, ≤ 72 chars>`

Types: `feat` (new framework capability), `test` (new/changed tests), `fix`, `refactor`, `docs`, `chore`, `ci`.

Good:
- `test(login): cover empty username and password validation`
- `fix(employee-list): wait for loader before reading record count`
- `docs: add automation test plan`

Avoid: `update`, `changes`, `final`, `wip`, commits that mix unrelated work.

## Pull requests

Title follows the commit format. The description states: what was added, how to run it (`mvn test -Dsuite=...`), and the result (pass/fail counts, report screenshot if useful). A template is provided in `.github/pull_request_template.md`.

**Reviewer checklist**
- [ ] No locators or `driver.findElement` in test classes (page objects only)
- [ ] No `Thread.sleep`; only explicit waits
- [ ] Tests are independent and clean up the data they create
- [ ] Assertions have meaningful messages; both positive and negative paths covered
- [ ] Test case added/updated in `docs/Test_Cases.md` / `.csv`
- [ ] No credentials, tokens or `target/` output committed
- [ ] Smoke suite passes locally (`mvn clean test -Dsuite=testng-smoke.xml`)

Merge with **Squash and merge** (or the team's agreed method), then delete the branch.

## Do not commit
`target/`, `.idea/`, `*.iml`, local logs, screenshots, real credentials (all covered by `.gitignore`).
