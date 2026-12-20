# Table 2. Breaking and recovering commits

Broken: methods that passed at the previous evaluated commit and do not pass here, with their failure kinds. Recovered: methods that did not pass at the previous evaluated commit and pass here.

| Index | Dev broken | Dev recovered | Ouédraogo broken | Ouédraogo recovered | KTester broken | KTester recovered | TestPilot broken | TestPilot recovered |
|---:|---|---:|---|---:|---|---:|---|---:|
| 1 | 0 | 0 | 2 (fail: 2) | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 2 | 0 | 0 | 0 | 2 | 1 (fail: 1) | 1 | 0 | 0 |
| 5 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 6 | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| 17 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 21 | 17 (compile-fail: 17) | 0 | 1 (fail: 1) | 0 | 24 (compile-fail: 24) | 0 | 0 | 0 |
| 22 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 25 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 26 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 28 | 11 (compile-fail: 11) | 0 | 555 (compile-fail: 550, fail: 5) | 0 | 39 (compile-fail: 22, fail: 17) | 0 | 17 (compile-fail: 8, fail: 9) | 0 |
| 29 | 0 | 0 | 37 (compile-fail: 37) | 0 | 17 (compile-fail: 17) | 0 | 8 (compile-fail: 8) | 0 |
| 30 | 0 | 0 | 0 | 0 | 0 | 0 | 1 (compile-fail: 1) | 0 |
| 32 | 0 | 0 | 166 (compile-fail: 165, fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 33 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 35 | 0 | 0 | 6 (fail: 6) | 0 | 1 (fail: 1) | 0 | 5 (fail: 5) | 0 |
| 38 | 0 | 0 | 0 | 37 | 0 | 9 | 0 | 7 |
| 41 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 43 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 44 | 0 | 0 | 0 | 0 | 9 (fail: 9) | 0 | 2 (fail: 2) | 0 |
| 52 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 53 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 54 | 0 | 0 | 1 (fail: 1) | 0 | 39 (compile-fail: 39) | 0 | 18 (compile-fail: 18) | 0 |
| 57 | 0 | 0 | 4 (fail: 4) | 7 | 1 (fail: 1) | 1 | 0 | 5 |
| 65 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 66 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 73 | 2 (fail: 2) | 0 | 0 | 0 | 9 (fail: 9) | 0 | 6 (fail: 6) | 0 |
| 77 | 0 | 0 | 9 (compile-fail: 6, fail: 3) | 0 | 7 (compile-fail: 4, fail: 3) | 0 | 4 (compile-fail: 1, fail: 3) | 0 |
| 83 | 0 | 0 | 0 | 0 | 3 (fail: 3) | 0 | 2 (fail: 2) | 0 |
| 86 | 0 | 0 | 64 (compile-fail: 64) | 0 | 21 (compile-fail: 20, fail: 1) | 0 | 3 (compile-fail: 3) | 0 |
| 87 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 88 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 90 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 91 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 92 | 27 (compile-fail: 27) | 0 | 13 (compile-fail: 13) | 0 | 30 (compile-fail: 30) | 0 | 6 (compile-fail: 6) | 0 |
| 97 | 0 | 0 | 8 (compile-fail: 8) | 0 | 8 (compile-fail: 8) | 0 | 7 (compile-fail: 1, fail: 6) | 0 |
| 98 | 6 (fail: 6) | 0 | 55 (compile-fail: 55) | 0 | 36 (compile-fail: 36) | 0 | 0 | 0 |
| 99 | 0 | 6 | 0 | 0 | 0 | 0 | 0 | 0 |
| 100 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 105 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 115 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 117 | 0 | 0 | 3 (fail: 3) | 0 | 2 (fail: 2) | 1 | 2 (fail: 2) | 0 |
| 121 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 123 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 125 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 127 | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| 134 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 135 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 142 | 24 (compile-fail: 24) | 0 | 13 (compile-fail: 12, fail: 1) | 0 | 173 (compile-fail: 173) | 0 | 25 (compile-fail: 23, fail: 2) | 0 |
| 148 | 0 | 0 | 6 (fail: 6) | 0 | 2 (fail: 2) | 0 | 5 (fail: 5) | 0 |
| 150 | 4 (compile-fail: 4) | 0 | 0 | 0 | 32 (compile-fail: 32) | 0 | 1 (compile-fail: 1) | 0 |
| 151 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 152 | 0 | 0 | 10 (compile-fail: 10) | 1 | 34 (compile-fail: 34) | 0 | 1 (compile-fail: 1) | 0 |
| 153 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 154 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 155 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 157 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 158 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 | 0 | 0 |
| 159 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 | 0 | 0 |
| 160 | 0 | 0 | 3 (fail: 3) | 1 | 0 | 0 | 1 (fail: 1) | 0 |
| 163 | 0 | 0 | 0 | 1 | 1 (fail: 1) | 0 | 0 | 0 |
| 164 | 0 | 9 | 0 | 11 | 0 | 27 | 0 | 0 |
| 165 | 0 | 0 | 46 (compile-fail: 46) | 0 | 24 (compile-fail: 24) | 0 | 6 (compile-fail: 6) | 0 |
| 172 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 173 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 182 | 0 | 0 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 183 | 0 | 0 | 34 (compile-fail: 34) | 0 | 11 (compile-fail: 11) | 1 | 0 | 0 |
| 184 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 186 | 0 | 0 | 0 | 0 | 3 (compile-fail: 3) | 0 | 3 (compile-fail: 3) | 0 |
| 187 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 188 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 190 | 0 | 0 | 1 (fail: 1) | 0 | 6 (fail: 6) | 0 | 2 (fail: 2) | 0 |
| 193 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 204 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 |
| 205 | 0 | 0 | 4 (fail: 4) | 0 | 0 | 0 | 2 (fail: 2) | 0 |
| 208 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 209 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 212 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 214 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 | 0 | 0 |
| 215 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 | 0 | 0 |
| 216 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 223 | 0 | 0 | 5 (fail: 5) | 0 | 5 (fail: 5) | 0 | 0 | 0 |
| 226 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 229 | 0 | 0 | 0 | 1 | 1 (fail: 1) | 0 | 0 | 0 |
| 231 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 1 | 0 | 0 |
| 234 | 0 | 0 | 10 (compile-fail: 8, fail: 2) | 1 | 10 (compile-fail: 10) | 0 | 0 | 0 |
| 235 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 237 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 240 | 0 | 0 | 0 | 0 | 7 (compile-fail: 7) | 0 | 1 (compile-fail: 1) | 0 |
| 241 | 6 (fail: 6) | 0 | 1 (fail: 1) | 0 | 35 (compile-fail: 35) | 0 | 12 (compile-fail: 7, fail: 5) | 0 |
| 242 | 1 (compile-fail: 1) | 0 | 19 (compile-fail: 19) | 1 | 40 (compile-fail: 40) | 0 | 5 (compile-fail: 5) | 0 |
| 246 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 247 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 251 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 252 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 254 | 0 | 0 | 60 (compile-fail: 60) | 0 | 15 (compile-fail: 15) | 0 | 3 (compile-fail: 3) | 0 |
| 260 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 261 | 0 | 0 | 0 | 1 | 3 (fail: 3) | 0 | 0 | 0 |
| 278 | 0 | 0 | 2 (fail: 2) | 0 | 3 (fail: 3) | 0 | 0 | 0 |
| 281 | 0 | 0 | 0 | 0 | 38 (compile-fail: 30, fail: 8) | 0 | 18 (compile-fail: 15, fail: 3) | 0 |
| 299 | 0 | 0 | 0 | 0 | 8 (fail: 8) | 0 | 0 | 0 |
