# Offline linguistic tools research (#158)

## Evidence

Pinned Algoo Grammalecte 2.3.0 and QuickJS-KT 1.1.3, unchanged production runtime.
Research PR #159, tested commit `97d918ed402f39e15e8bfaffda74174a3126de7d`.
[Android instrumentation run](https://github.com/zefutoff/grammalecte-android/actions/runs/53317825584).
CI, CodeQL, vendored engine smoke test and Android instrumentation all passed.

| API | Engine initialization (ms) | Engine native heap delta (bytes) | Formatter load (ms) | Formatter native heap delta (bytes) | 300 warm calls (ms) | Instrumentation tests |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 26 | 527 | 33787216 | 1 | 187680 | 50 | 70 |
| 35 | 719 | 31631904 | 2 | 101280 | 66 | 72 |
| 37 | 492 | 32401472 | 2 | 99616 | 29 | 72 |

All 214 instrumentation executions passed, including existing regression tests.
The research probes exercise packaged assets on JVM and Android: whitespace,
nonbreaking punctuation spacing, rule idempotence, one URL, regular and irregular
conjugation, one compound tense, unknown verbs, ambiguous lemmas and morphology,
unknown words and dictionary switching.

## Interpretation and limitations

These are single exploratory emulator observations, not statistically robust
benchmarks or physical-device measurements. Native heap deltas are process-wide
and do not measure total memory or peak usage. Warm calls comprise 100 evaluations
of each of the three APIs, excluding initialization. No per-tool latency
distribution or production startup regression comparison has been established.
The formatter is loaded after the existing engine scripts; conjugation and
lexical scripts are already loaded by the current engine.

No production source, vendored asset, engine pin, production dependency or
permission is changed by the research. The existing packaged assets and notices
are reused; release APK size and license packaging should be checked in the
implementation PRs. Test-only runtime dependencies reuse existing versions.

## Implementation direction

- #162: explicit typographic preview and confirmation; load formatter on demand.
  Validate option isolation, broader URL/email/Unicode preservation and selection safety.
- #163: dedicated conjugator using existing conj and Verb APIs.
- #164: lexical lookup preserving ambiguity and dictionary preferences.

Keep the upstream pin unchanged pending Algoo guidance. Defer thesaurus.
Use separate feature PRs with production integration, physical DEV validation,
startup and memory regression checks, and release packaging verification.
The research demonstrates feasibility, not completed feature acceptance.
