# Table 5. Test outcomes

Always pass: passes at every evaluated commit. Recovered: did not pass at one or more evaluated commits and passes at the last one. Broken at end: does not pass at the last evaluated commit, split by its state there. Broken commits: evaluated commits where a method did not pass, over methods with at least one.

| Group | Methods | Always pass | Recovered | Broken at end | Compile failure | Run failure | Absent | Broken commits: median | min | max |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 513 | 415 (80.9%) | 15 (2.9%) | 83 (16.2%) | 79 | 4 | 0 | 113 | 1 | 193 |
| Ouédraogo | 8399 | 7268 (86.5%) | 56 (0.7%) | 1075 (12.8%) | 1041 | 34 | 0 | 184 | 5 | 188 |
| KTester | 9421 | 8720 (92.6%) | 38 (0.4%) | 663 (7.0%) | 579 | 84 | 0 | 113 | 2 | 209 |
| TestPilot | 4131 | 3964 (96.0%) | 12 (0.3%) | 155 (3.8%) | 99 | 56 | 0 | 113 | 8 | 188 |
