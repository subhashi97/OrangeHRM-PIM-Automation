## What
<!-- What does this PR add or change? -->

## How to run
```
mvn clean test -Dsuite=testng-smoke.xml
```

## Result
<!-- pass / fail counts, link or screenshot of the report -->

## Checklist
- [ ] Locators only in page objects; no `Thread.sleep`
- [ ] Tests are independent and clean up their data
- [ ] Test cases added/updated in `docs/Test_Cases.md` and `.csv`
- [ ] No credentials or `target/` output committed
- [ ] Smoke suite passes locally
