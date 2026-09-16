# Campus Event Booking — SonarQube quality gate demo

Demo project for **Business Application Development**, Mahidol ICT.

**Team:** Thar Lin Htet · Honey Linn · Mi Hsu Myat Win Myint

---

## The pain point

Our software team ships bugs and security vulnerabilities to production. As the
team grows and new developers join, code review is done entirely by hand, so
reviewers don't catch every issue consistently — especially when deadlines are
tight. Some bad code makes it all the way to production before anyone notices.

Manual review is the bottleneck, and it fails in a predictable way: the reviewer
is a human being reading a diff under time pressure.

## The proposed solution

Put **SonarQube** in the CI/CD pipeline. Every pull request is scanned
automatically for bugs, security vulnerabilities, and bad code patterns. If the
change does not meet the quality standard, the **quality gate** fails, the CI
check goes red, and branch protection blocks the merge.

The human reviewer still reviews design and intent. The machine handles the
part humans are bad at: applying ~600 rules to every line, every time, without
getting tired.

## What this repository actually is

A small, working Java service (search campus events, book a seat, hash
passwords) with a real CI pipeline attached. It exists to be **demonstrated**:

| Branch | State | Quality gate |
| --- | --- | --- |
| `main` | Clean code, 97% line coverage | **Passes** — merge allowed |
| `feature/discount-codes` | A realistic bad pull request | **Fails** — merge blocked |

Opening `feature/discount-codes` as a pull request against `main` reproduces the
whole story end to end.

---

## Quick start

Requires **JDK 17+** and **Docker**. Maven is not required — the repo ships the
Maven Wrapper (`./mvnw`).

### 1. Run the application

```bash
./mvnw -q compile exec:java
```

### 2. Run the tests

```bash
./mvnw verify
```

Coverage lands in `target/site/jacoco/index.html`.

### 3. Run the whole quality gate locally

```bash
./scripts/run-local-demo.sh
```

This starts SonarQube in Docker, waits for it, mints an analysis token, builds,
tests, scans, and **exits non-zero if the quality gate fails**. First run pulls
the image and takes a few minutes; later runs take about 60 seconds.

Report: <http://localhost:9000/dashboard?id=campus-event-booking>
(login `admin` / `Demo-Sonar-2026`).

Stop it with `docker compose down`, or `docker compose down -v` to wipe history.

---

## The demo

```bash
# The clean baseline — gate passes
git checkout main
./scripts/run-local-demo.sh          # exit code 0

# The bad pull request — gate fails
git checkout feature/discount-codes
./scripts/run-local-demo.sh          # exit code 1
```

Then open the dashboard and walk through what SonarQube found. See
[`docs/DEMO_SCRIPT.md`](docs/DEMO_SCRIPT.md) for the run order and talking
points.

### What the bad branch plants, and what catches it

Every issue below is something a tired reviewer plausibly misses in a 300-line
diff.

| Planted in `DiscountService` / `EventRepository` | SonarQube finds | Rule |
| --- | --- | --- |
| SQL built by string concatenation | Vulnerability (Blocker) | `java:S3649` |
| Hardcoded credential in source | Vulnerability | `java:S2068` |
| MD5 used to hash a password | Security hotspot | `java:S4790` |
| `Connection` never closed | Bug — resource leak | `java:S2095` |
| Dereference of a value that can be null | Bug | `java:S2259` |
| Method with cognitive complexity 22 | Code smell | `java:S3776` |
| Two duplicated blocks | Duplication on new code | gate condition |
| No tests for any of it | Coverage on new code ≈ 0% | gate condition |

The **exploit is real**, not theoretical — the bad branch's `Main` demonstrates
the injected query dumping every event row, including ones the search should
never return.

---

## The pipeline

![Architecture](docs/architecture.svg)

Sequence of a pull request that gets blocked:

![Blocked pull request](docs/sequence-pr-blocked.svg)

### Two workflows are included

**`.github/workflows/pr-quality-gate.yml`** — the one that runs here. It boots a
throwaway SonarQube *inside the GitHub runner*, so the demo works on a fresh
clone with no account and no secrets. Self-contained, but the server is
discarded after every run.

**`.github/workflows/sonarcloud.yml`** — how you'd really do it. Analysis goes to
a hosted SonarQube Cloud project that keeps history across runs and comments
findings inline on the pull request. Needs a `SONAR_TOKEN` secret, so it is
disabled by default (`if: ${{ false }}`).

### Making the gate actually block a merge

The scan failing is only half of it. In GitHub:

**Settings → Branches → Add branch ruleset** for `main` → require a pull
request, then **Require status checks to pass** and select
**`Build, test and scan`**.

Without that, a red check is only a suggestion.

---

## Honest limitations

- **SonarQube Community Build analyses one branch only.** True pull-request
  analysis (decorating the PR, scoping "new code" to just the diff) needs
  Developer Edition or SonarQube Cloud. Our self-contained workflow therefore
  analyses the branch as a whole project; on a project's first analysis
  SonarQube treats all code as new code, which is enough to make the gate fire.
- **A quality gate is not a security audit.** Static analysis finds known bad
  patterns; it does not understand your business logic, and it will not find a
  flaw in how you decided to price a booking.
- **False positives exist.** Someone has to own triage, or the team learns to
  ignore the gate — which is worse than not having one.
- The admin password in `scripts/provision-token.sh` is hardcoded on purpose:
  the server is a disposable demo container. Do not copy that pattern.
