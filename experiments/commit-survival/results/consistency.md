# Consistency checks

```json
{
  "transition_identity": true,
  "alive_within_denominator": true,
  "never_failed_at_most_alive": true,
  "never_failed_nonincreasing": true,
  "index_zero_equals_denominators": true,
  "raw_records": 1184,
  "expected_raw_records": 1184,
  "raw_count_matches": true,
  "missing_records": [],
  "build_fail_indices": [
    11,
    68,
    70,
    79
  ],
  "measured_raw_records": 1184,
  "derived_raw_records": 0,
  "expected_measured_raw_records": 1184,
  "expected_derived_raw_records": 0,
  "skipped_indices": [
    9,
    14,
    23,
    27,
    34,
    42,
    45,
    46,
    47,
    50,
    51,
    56,
    59,
    67,
    69,
    72,
    74,
    75,
    78,
    82,
    89,
    94,
    96,
    101,
    102,
    103,
    104,
    106,
    108,
    109,
    112,
    113,
    116,
    119,
    124,
    126,
    128,
    136,
    137,
    138,
    143,
    162,
    168,
    169,
    174,
    176,
    178,
    179,
    191,
    196,
    197,
    203,
    210,
    211,
    217,
    219,
    220,
    221,
    222,
    224,
    225,
    227,
    228,
    232,
    233,
    236,
    243,
    250,
    255,
    256,
    257,
    258,
    265,
    274,
    275,
    276,
    277,
    279,
    282,
    283,
    284,
    285,
    286,
    289,
    291,
    294
  ]
}
```

dev: excluded after control at t: 13; denominator used: 513
ouedraogo: excluded after control at t: 1; denominator used: 8399
ktester: excluded after control at t: 4; denominator used: 9421
testpilot: excluded after control at t: 2; denominator used: 4131

Coverage: identical executable line sets across all 4 groups at 164 indices. Required indices: 167. Missing measurements: 12 (enumerated in coverage-consistency.json).

## Four-group checks

| Check | Dev | Ouédraogo | KTester | TestPilot |
|---|---:|---:|---:|---:|
| Fixed denominator | 513 | 8399 | 9421 | 4131 |
| Passing at the last index | 430 | 7324 | 8758 | 3976 |
| Survival records | 296 | 296 | 296 | 296 |
| Coverage records | 211 | 211 | 211 | 211 |
| Matching executable universes | 164 | 164 | 164 | 164 |
