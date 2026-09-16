# Demo script

Run order and talking points for the live demo. Budget about 4 minutes of the
10, leaving time for the scenario and the technology.

## Before class

Do this while you have a reliable network. It pulls ~800 MB.

```bash
docker compose up -d
./scripts/wait-for-sonarqube.sh
export SONAR_TOKEN="$(./scripts/provision-token.sh)"
./scripts/setup-quality-gate.sh
```

Leave the container running. If you must restart it, everything above is
re-runnable and takes about a minute once the image is cached.

> **Have a fallback.** Screenshot the failed dashboard the night before. If the
> room's projector or network misbehaves, you still have the evidence.

## The run

### 1. Show the clean baseline passes (~45s)

```bash
git checkout main
./scripts/run-local-demo.sh
```

> "This is our service as it stands. The pipeline builds it, runs the tests,
> scans it, and the quality gate says pass. Exit code zero — CI is green, the
> merge button works."

### 2. Show the pull request a reviewer would have to catch (~60s)

```bash
git checkout feature/discount-codes
git diff main --stat
```

> "A teammate adds discount codes and a better search. Just under 200 lines. It compiles,
> and every existing test still passes — so nothing here would stop it."

Open `DiscountService.java` and scroll it once. Do not explain the bugs yet.

> "Would you catch everything wrong in this file, at 6pm, with four other
> reviews waiting?"

### 3. Prove the vulnerability is real (~45s)

```bash
./mvnw -q compile exec:java
```

Point at the last block of output:

> "The new search is looking for `zzz`, which matches no event. It returns all
> three rows. That's SQL injection, and it is running right now on my laptop."

### 4. Run the gate on the bad branch (~60s)

```bash
./scripts/run-local-demo.sh
```

> "Same pipeline, same command. Quality gate failed, exit code one. In CI that
> is a red check, and with branch protection on, the merge button is disabled.
> Nobody had to notice anything."

### 5. Walk the dashboard (~60s)

<http://localhost:9000/dashboard?id=campus-event-booking> — `admin` /
`Demo-Sonar-2026`.

Show, in this order:

1. **The gate summary** — five failed conditions, in red.
2. **4 blockers**, all `java:S2095` — a `Connection` and `Statement` leaked on
   every redemption. A load test would find this in production; a reviewer
   rarely does.
3. **`java:S2077`** on the concatenated SQL — the thing you just exploited.
4. **`java:S2068`** hardcoded credential and **`java:S4790`** MD5.
5. **`java:S3776`** — cognitive complexity 34 against a limit of 15.
6. **Coverage 56.3%** against the 80% the gate requires.

> "Seven rule violations plus the coverage and duplication thresholds, in about
> twenty seconds, with no human involved. The reviewer now gets to spend their attention on
> whether the discount logic is the right business rule — which is the part a
> machine cannot check."

## Questions you should expect

**"Doesn't this just annoy developers?"**
It does if you turn everything on at once on a legacy codebase. That is why
SonarQube's default model is *clean as you code*: the gate judges new and
changed code, so the existing mess does not block today's work.

**"What about false positives?"**
They happen. Someone has to own triage and mark them "won't fix" with a reason.
A gate nobody trusts gets bypassed, which is worse than no gate.

**"Why not just use a linter?"**
A linter checks style in your editor. This is a *gate* — a server-side decision
with history, ratings, and the authority to block a merge. The enforcement is
the point, not the rules.

**"Could a developer bypass it?"**
Only someone with admin rights on the repository, and GitHub records it. That is
the right trade-off: possible in an emergency, visible afterwards.

## If something breaks

| Symptom | Fix |
| --- | --- |
| `Cannot connect to the Docker daemon` | Start Docker Desktop, then `docker compose up -d`. |
| SonarQube never reaches UP | `docker compose logs sonarqube`. Usually memory — give Docker 4 GB+. |
| `SONAR_TOKEN must be set` | `export SONAR_TOKEN="$(./scripts/provision-token.sh)"` |
| Gate passes on the bad branch | The gate was not attached. Re-run `./scripts/setup-quality-gate.sh`. |
| Want a clean slate | `docker compose down -v`, then redo the "Before class" steps. |
