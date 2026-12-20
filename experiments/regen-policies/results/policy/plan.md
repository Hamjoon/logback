# Regeneration plan

Baseline (read-only): `/opt/experiment/experiment-projects/logback/experiments/commit-survival`

| Group | Trigger | Tag | Requested index | Evaluable index | Baseline alive / denominator | Missing scope classes |
|---|---|---|---:|---:|---:|---|
| dev | release | v_1.5.7 | 87 | 87 | 483 / 513 |  |
| dev | release | v_1.5.19 | 201 | 201 | 437 / 513 | ch.qos.logback.core.boolex.JaninoEventEvaluatorBase, ch.qos.logback.core.joran.event.stax.BodyEvent, ch.qos.logback.core.joran.event.stax.EndEvent, ch.qos.logback.core.joran.event.stax.StartEvent, ch.qos.logback.core.joran.event.stax.StaxEvent, ch.qos.logback.core.joran.event.stax.StaxEventRecorder |
| ouedraogo | release | v_1.5.7 | 87 | 87 | 7601 / 8399 |  |
| ouedraogo | release | v_1.5.19 | 201 | 201 | 7424 / 8399 | ch.qos.logback.core.boolex.JaninoEventEvaluatorBase, ch.qos.logback.core.joran.event.stax.BodyEvent, ch.qos.logback.core.joran.event.stax.EndEvent, ch.qos.logback.core.joran.event.stax.StartEvent, ch.qos.logback.core.joran.event.stax.StaxEvent, ch.qos.logback.core.joran.event.stax.StaxEventRecorder |
| ktester | release | v_1.5.7 | 87 | 87 | 9258 / 9421 |  |
| ktester | release | v_1.5.19 | 201 | 201 | 8923 / 9421 | ch.qos.logback.core.boolex.JaninoEventEvaluatorBase, ch.qos.logback.core.joran.event.stax.BodyEvent, ch.qos.logback.core.joran.event.stax.EndEvent, ch.qos.logback.core.joran.event.stax.StartEvent, ch.qos.logback.core.joran.event.stax.StaxEvent, ch.qos.logback.core.joran.event.stax.StaxEventRecorder |
| testpilot | release | v_1.5.7 | 87 | 87 | 4077 / 4131 |  |
| testpilot | release | v_1.5.19 | 201 | 201 | 4018 / 4131 | ch.qos.logback.core.boolex.JaninoEventEvaluatorBase, ch.qos.logback.core.joran.event.stax.BodyEvent, ch.qos.logback.core.joran.event.stax.EndEvent, ch.qos.logback.core.joran.event.stax.StartEvent, ch.qos.logback.core.joran.event.stax.StaxEvent, ch.qos.logback.core.joran.event.stax.StaxEventRecorder |

dev: threshold never reached (or triggers disabled).

ouedraogo: threshold never reached (or triggers disabled).

ktester: threshold never reached (or triggers disabled).

testpilot: threshold never reached (or triggers disabled).

## Distinct pools

- `dev/87` at `5e9f47fc6413386785c09c827814cfeb7095d8da`
- `dev/201` at `e572d4f87f06674788eb3ca7148e8d1dffc615fa`
- `ktester/87` at `5e9f47fc6413386785c09c827814cfeb7095d8da`
- `ktester/201` at `e572d4f87f06674788eb3ca7148e8d1dffc615fa`
- `ouedraogo/87` at `5e9f47fc6413386785c09c827814cfeb7095d8da`
- `ouedraogo/201` at `e572d4f87f06674788eb3ca7148e8d1dffc615fa`
- `testpilot/87` at `5e9f47fc6413386785c09c827814cfeb7095d8da`
- `testpilot/201` at `e572d4f87f06674788eb3ca7148e8d1dffc615fa`
