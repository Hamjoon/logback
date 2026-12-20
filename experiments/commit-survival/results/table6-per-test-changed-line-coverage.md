# Table 6. Per-test changed-line coverage

A pair is one test method at one evaluated commit with at least one executable changed line, where the method ran (passing or failing). A pair touches when the method executes at least one of that commit's changed lines.

| Group | Union covered / executable | Pairs | Pairs touching | Mean coverage, all pairs | Mean coverage, touching pairs | Best single test, mean over commits | Methods with pairs, none touching | Methods without a pair |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 456 / 2248 (20.28%) | 45161 | 1364 (3.0%) | 0.80% | 26.33% | 25.65% | 207 / 513 | 0 / 513 |
| Ouédraogo | 319 / 2248 (14.19%) | 751488 | 1438 (0.2%) | 0.03% | 18.02% | 21.55% | 7608 / 8399 | 0 / 8399 |
| KTester | 530 / 2248 (23.58%) | 903037 | 4513 (0.5%) | 0.07% | 14.49% | 29.44% | 7226 / 9421 | 0 / 9421 |
| TestPilot | 468 / 2248 (20.82%) | 403992 | 1997 (0.5%) | 0.09% | 17.88% | 25.26% | 3103 / 4131 | 0 / 4131 |

The union is line-weighted over all commits. The per-test means are pair-weighted. A method without a pair was not observed at any commit with executable changed lines (its group's coverage was unavailable there, or the method did not run): whether it touches changed lines is unknown.
