# Table 1. Survival by event

Cells show methods passing at the index. Rows are t, the last index and every index where a count changed.

| Index | Date | Subject | Dev | Ouédraogo | KTester | TestPilot |
|---:|---|---|---:|---:|---:|---:|
| 0 | 2023-11-27 | t = 88abf59a18720854f4f55feb8d8f6951cfaf6037 | 513 (100.0%) | 8399 (100.0%) | 9421 (100.0%) | 4131 (100.0%) |
| 1 | 2023-11-28 | remove superflus system.out call | 513 (100.0%) | 8397 (100.0%) | 9420 (100.0%) | 4131 (100.0%) |
| 2 | 2023-11-28 | prepare release 1.4.13 | 513 (100.0%) | 8399 (100.0%) | 9420 (100.0%) | 4131 (100.0%) |
| 5 | 2023-12-01 | prepare release 1.4.14 | 513 (100.0%) | 8399 (100.0%) | 9418 (100.0%) | 4131 (100.0%) |
| 6 | 2023-12-04 | start work on 1.4.15-SNAPSHOT | 513 (100.0%) | 8399 (100.0%) | 9420 (100.0%) | 4131 (100.0%) |
| 17 | 2024-02-16 | fix issues/779 using Multi-Release jar | 513 (100.0%) | 8399 (100.0%) | 9418 (100.0%) | 4131 (100.0%) |
| 21 | 2024-02-22 | extract AggregationAssessor class from PropertyGetter | 496 (96.7%) | 8398 (100.0%) | 9394 (99.7%) | 4131 (100.0%) |
| 22 | 2024-02-22 | change variable name | 496 (96.7%) | 8399 (100.0%) | 9394 (99.7%) | 4131 (100.0%) |
| 25 | 2024-02-24 | mark some methods public, more defensive code | 496 (96.7%) | 8398 (100.0%) | 9394 (99.7%) | 4131 (100.0%) |
| 26 | 2024-02-26 | use release flag for the compiler-plugin | 496 (96.7%) | 8399 (100.0%) | 9394 (99.7%) | 4131 (100.0%) |
| 28 | 2024-02-26 | refactoring Property* related code | 485 (94.5%) | 7844 (93.4%) | 9355 (99.3%) | 4114 (99.6%) |
| 29 | 2024-02-27 | introduce ContextAwarePropertyContainer, corresponding refactorings | 485 (94.5%) | 7807 (93.0%) | 9338 (99.1%) | 4106 (99.4%) |
| 30 | 2024-02-27 | more fine tuning of propertyModelHandler and co | 485 (94.5%) | 7807 (93.0%) | 9338 (99.1%) | 4105 (99.4%) |
| 32 | 2024-02-28 | prepare release 1.5.1 | 485 (94.5%) | 7641 (91.0%) | 9338 (99.1%) | 4105 (99.4%) |
| 33 | 2024-02-28 | start work on  1.5.2-SNAPSHOT | 485 (94.5%) | 7642 (91.0%) | 9338 (99.1%) | 4105 (99.4%) |
| 35 | 2024-03-02 | add NoAutoStartUtil.shouldBeStarted method | 485 (94.5%) | 7636 (90.9%) | 9337 (99.1%) | 4100 (99.2%) |
| 38 | 2024-03-04 | fix /issues/785 | 485 (94.5%) | 7673 (91.4%) | 9346 (99.2%) | 4107 (99.4%) |
| 41 | 2024-03-07 | StatusPrinter2 replaces StatusPrinter | 485 (94.5%) | 7672 (91.3%) | 9346 (99.2%) | 4107 (99.4%) |
| 43 | 2024-03-16 | better reports in TimeBasedArchiveRemover | 485 (94.5%) | 7673 (91.4%) | 9346 (99.2%) | 4107 (99.4%) |
| 44 | 2024-03-16 | add an instance version of StatusPrinter | 485 (94.5%) | 7673 (91.4%) | 9337 (99.1%) | 4105 (99.4%) |
| 52 | 2024-04-09 | fix JaninoEvaluator issue/800, prepare release 1.5.4 | 485 (94.5%) | 7673 (91.4%) | 9336 (99.1%) | 4105 (99.4%) |
| 53 | 2024-04-09 | start work on 1.5.5-SNAPSHOT | 485 (94.5%) | 7673 (91.4%) | 9337 (99.1%) | 4105 (99.4%) |
| 54 | 2024-04-10 | migrate IncludeAction code to IncludeModelHandler, LOGBACK-1746 | 485 (94.5%) | 7672 (91.3%) | 9298 (98.7%) | 4087 (98.9%) |
| 57 | 2024-04-11 | Search for @NoAutoStart annotations in ancestor hierarchy, implemented interfaces and meta-annotations (#531) | 485 (94.5%) | 7675 (91.4%) | 9298 (98.7%) | 4092 (99.1%) |
| 65 | 2024-04-17 | prepare release 1.5.6 | 485 (94.5%) | 7674 (91.4%) | 9298 (98.7%) | 4092 (99.1%) |
| 66 | 2024-04-22 | start work on 1.5.7-SNAPSHOT | 485 (94.5%) | 7675 (91.4%) | 9298 (98.7%) | 4092 (99.1%) |
| 73 | 2024-08-03 | ongoing work on ConversionRule support | 483 (94.2%) | 7675 (91.4%) | 9289 (98.6%) | 4086 (98.9%) |
| 77 | 2024-08-09 | migrate conversionWord to model based configuration, add MaskedKeyValuePairConverter | 483 (94.2%) | 7666 (91.3%) | 9282 (98.5%) | 4082 (98.8%) |
| 83 | 2024-08-14 | fix race condition reported in LOGBACK-1362 | 483 (94.2%) | 7666 (91.3%) | 9279 (98.5%) | 4080 (98.8%) |
| 86 | 2024-08-15 | only one shutdown hooks allowed, locks during LoggerContext.stop operation, fixes LOGBACK-1551 | 483 (94.2%) | 7602 (90.5%) | 9258 (98.3%) | 4077 (98.7%) |
| 87 | 2024-08-15 | prepare release 1.5.7 | 483 (94.2%) | 7601 (90.5%) | 9258 (98.3%) | 4077 (98.7%) |
| 88 | 2024-08-15 | start work on 1.5.8-SNAPSHOT | 483 (94.2%) | 7601 (90.5%) | 9257 (98.3%) | 4077 (98.7%) |
| 90 | 2024-08-28 | more threads and forks while testing | 483 (94.2%) | 7602 (90.5%) | 9257 (98.3%) | 4077 (98.7%) |
| 91 | 2024-08-28 | tomcat is not needed | 483 (94.2%) | 7602 (90.5%) | 9258 (98.3%) | 4077 (98.7%) |
| 92 | 2024-08-30 | moving to counter based file size computation instead of calling file.length() | 456 (88.9%) | 7589 (90.4%) | 9228 (98.0%) | 4071 (98.5%) |
| 97 | 2024-09-04 | further progress on PropertyConfigurator | 456 (88.9%) | 7581 (90.3%) | 9220 (97.9%) | 4064 (98.4%) |
| 98 | 2024-09-06 | reloadable properties configuration | 450 (87.7%) | 7526 (89.6%) | 9184 (97.5%) | 4064 (98.4%) |
| 99 | 2024-09-06 | less chatty output fixes tests | 456 (88.9%) | 7526 (89.6%) | 9184 (97.5%) | 4064 (98.4%) |
| 100 | 2024-09-06 | faster test for propertyConfigurator reloading | 456 (88.9%) | 7525 (89.6%) | 9184 (97.5%) | 4064 (98.4%) |
| 105 | 2024-09-06 | adapt forkCount to number of cores | 456 (88.9%) | 7526 (89.6%) | 9184 (97.5%) | 4064 (98.4%) |
| 115 | 2024-09-07 | start work on 1.5.9-SNAPSHOT | 456 (88.9%) | 7526 (89.6%) | 9183 (97.5%) | 4064 (98.4%) |
| 117 | 2024-09-20 | fix issues/861 | 456 (88.9%) | 7523 (89.6%) | 9182 (97.5%) | 4062 (98.3%) |
| 121 | 2024-09-21 | fix writing the header for RollingFileAppender (#862) | 456 (88.9%) | 7523 (89.6%) | 9183 (97.5%) | 4062 (98.3%) |
| 123 | 2024-10-07 | adding http scan capability, had to move tests | 456 (88.9%) | 7523 (89.6%) | 9182 (97.5%) | 4062 (98.3%) |
| 125 | 2024-10-08 | prepare release 1.5.9 | 456 (88.9%) | 7523 (89.6%) | 9180 (97.4%) | 4062 (98.3%) |
| 127 | 2024-10-08 | start work on 1.5.10-SNAPSHOT | 456 (88.9%) | 7523 (89.6%) | 9182 (97.5%) | 4062 (98.3%) |
| 134 | 2024-10-15 | prepare release of version 1.5.11 | 456 (88.9%) | 7523 (89.6%) | 9181 (97.5%) | 4062 (98.3%) |
| 135 | 2024-10-15 | start work on 1.5.12-SNAPSHOT | 456 (88.9%) | 7523 (89.6%) | 9182 (97.5%) | 4062 (98.3%) |
| 142 | 2024-10-28 | migrate to instance supplier instead of class name | 432 (84.2%) | 7510 (89.4%) | 9009 (95.6%) | 4037 (97.7%) |
| 148 | 2024-12-02 | ThreadPoolExecutor now uses LinkedBlockingQueue instead of SynchronousQueue. See comments in the code. | 432 (84.2%) | 7504 (89.3%) | 9007 (95.6%) | 4032 (97.6%) |
| 150 | 2024-12-10 | remove StaxEventRecorder | 428 (83.4%) | 7504 (89.3%) | 8975 (95.3%) | 4031 (97.6%) |
| 151 | 2024-12-17 | prevent Server-Side Request Forgery (SSRF) attacks by ignoring external DTD files in DOCTYPE | 428 (83.4%) | 7503 (89.3%) | 8975 (95.3%) | 4031 (97.6%) |
| 152 | 2024-12-18 | remove JaninoEventEvaluator | 428 (83.4%) | 7494 (89.2%) | 8941 (94.9%) | 4030 (97.6%) |
| 153 | 2024-12-18 | CORE_POOL_SIZE set to 4 | 428 (83.4%) | 7495 (89.2%) | 8941 (94.9%) | 4030 (97.6%) |
| 154 | 2024-12-18 | prepare release 1.5.13 | 428 (83.4%) | 7495 (89.2%) | 8940 (94.9%) | 4030 (97.6%) |
| 155 | 2024-12-19 | start work on 1.5.14-SNAPSHOT | 428 (83.4%) | 7495 (89.2%) | 8941 (94.9%) | 4030 (97.6%) |
| 157 | 2024-12-19 | prepare release 1.5.14 | 428 (83.4%) | 7494 (89.2%) | 8941 (94.9%) | 4030 (97.6%) |
| 160 | 2024-12-20 | check that logback-classic and logback-core are identical | 428 (83.4%) | 7492 (89.2%) | 8941 (94.9%) | 4029 (97.5%) |
| 163 | 2024-12-23 | start work on 1.5.16-SNAPSHOT | 428 (83.4%) | 7493 (89.2%) | 8940 (94.9%) | 4029 (97.5%) |
| 164 | 2024-12-27 | fix issues/860 | 437 (85.2%) | 7504 (89.3%) | 8967 (95.2%) | 4029 (97.5%) |
| 165 | 2024-12-28 | remove stax related code | 437 (85.2%) | 7458 (88.8%) | 8943 (94.9%) | 4023 (97.4%) |
| 172 | 2025-01-06 | start work on 1.5.17-SNAPSHOT | 437 (85.2%) | 7458 (88.8%) | 8942 (94.9%) | 4023 (97.4%) |
| 173 | 2025-01-06 | fix issues/753 for the second time | 437 (85.2%) | 7458 (88.8%) | 8943 (94.9%) | 4023 (97.4%) |
| 182 | 2025-02-25 | start work on 1.5.18-SNAPSHOT | 437 (85.2%) | 7457 (88.8%) | 8942 (94.9%) | 4023 (97.4%) |
| 183 | 2025-03-07 | introduce strategy based compression | 437 (85.2%) | 7423 (88.4%) | 8932 (94.8%) | 4023 (97.4%) |
| 184 | 2025-03-14 | add xz compression support with tests | 437 (85.2%) | 7424 (88.4%) | 8932 (94.8%) | 4023 (97.4%) |
| 186 | 2025-03-18 | If compression mode is XZ but the XZ library is missing, then fallback to GZ compression. | 437 (85.2%) | 7424 (88.4%) | 8929 (94.8%) | 4020 (97.3%) |
| 187 | 2025-03-18 | remove references to AccessController marked for deletion in the JDK | 437 (85.2%) | 7423 (88.4%) | 8929 (94.8%) | 4020 (97.3%) |
| 188 | 2025-03-18 | prepare release 1.5.18 | 437 (85.2%) | 7424 (88.4%) | 8929 (94.8%) | 4020 (97.3%) |
| 190 | 2025-03-21 | slighltly better configuration watch list reporting | 437 (85.2%) | 7423 (88.4%) | 8923 (94.7%) | 4018 (97.3%) |
| 193 | 2025-09-29 | disallow new in if condition attribute in config files | 437 (85.2%) | 7424 (88.4%) | 8923 (94.7%) | 4018 (97.3%) |
| 204 | 2025-10-15 | provide an alternative to Janino based conditional configuration processing - Part 1 | 437 (85.2%) | 7424 (88.4%) | 8922 (94.7%) | 4017 (97.2%) |
| 205 | 2025-10-16 |     provide an alternative to Janino based conditional configuration processing - Part 2 | 437 (85.2%) | 7420 (88.3%) | 8922 (94.7%) | 4015 (97.2%) |
| 208 | 2025-10-18 | prepare release 1.5.20 | 437 (85.2%) | 7420 (88.3%) | 8921 (94.7%) | 4015 (97.2%) |
| 209 | 2025-10-19 | start work on 1.5.21-SNAPSHOT | 437 (85.2%) | 7420 (88.3%) | 8922 (94.7%) | 4015 (97.2%) |
| 212 | 2025-10-20 | improved GZ compression | 437 (85.2%) | 7419 (88.3%) | 8922 (94.7%) | 4015 (97.2%) |
| 216 | 2025-10-23 | add support for parameterized unit tests | 437 (85.2%) | 7420 (88.3%) | 8922 (94.7%) | 4015 (97.2%) |
| 223 | 2025-10-30 | most subclasses of UnsynchronizedAppenderBase do not need a reentry guard | 437 (85.2%) | 7415 (88.3%) | 8917 (94.7%) | 4015 (97.2%) |
| 226 | 2025-11-01 | minor - remove superflous call to Objects.requireNonNull | 437 (85.2%) | 7414 (88.3%) | 8917 (94.7%) | 4015 (97.2%) |
| 229 | 2025-11-10 | prepare release 1.5.21 | 437 (85.2%) | 7415 (88.3%) | 8916 (94.6%) | 4015 (97.2%) |
| 231 | 2025-11-10 | update angus, greenmail versions | 437 (85.2%) | 7414 (88.3%) | 8917 (94.7%) | 4015 (97.2%) |
| 234 | 2025-11-24 | use a slightly more sophisticated guard for printing status messages | 437 (85.2%) | 7405 (88.2%) | 8907 (94.5%) | 4015 (97.2%) |
| 235 | 2025-11-27 | remove unused import | 437 (85.2%) | 7404 (88.2%) | 8907 (94.5%) | 4015 (97.2%) |
| 237 | 2025-12-11 | fix status printing of variable substitution when the variable name contains any of the strings "password" or "secret" or "confidential" | 437 (85.2%) | 7405 (88.2%) | 8907 (94.5%) | 4015 (97.2%) |
| 240 | 2025-12-19 | remove unused method, minor comment edits | 437 (85.2%) | 7405 (88.2%) | 8900 (94.5%) | 4014 (97.2%) |
| 241 | 2025-12-20 | in response to issues/959, collision detection is now done by FileCollisionAnalyser and not within File*Appender in start() | 431 (84.0%) | 7404 (88.2%) | 8865 (94.1%) | 4002 (96.9%) |
| 242 | 2025-12-20 | In Context, remove collision map | 430 (83.8%) | 7386 (87.9%) | 8825 (93.7%) | 3997 (96.8%) |
| 246 | 2025-12-21 | start work on 1.5.24-SNAPSHOT | 430 (83.8%) | 7385 (87.9%) | 8825 (93.7%) | 3997 (96.8%) |
| 247 | 2026-01-05 | added ExpressionPropertyCondition capable of parsing logical expressions on properties | 430 (83.8%) | 7386 (87.9%) | 8825 (93.7%) | 3997 (96.8%) |
| 251 | 2026-01-06 | prepare release 1.5.24 | 430 (83.8%) | 7386 (87.9%) | 8824 (93.7%) | 3997 (96.8%) |
| 252 | 2026-01-06 | start work on 1.5.25-SNAPSHOT | 430 (83.8%) | 7386 (87.9%) | 8825 (93.7%) | 3997 (96.8%) |
| 254 | 2026-01-15 | check for undeclared by referenced appenders | 430 (83.8%) | 7326 (87.2%) | 8810 (93.5%) | 3994 (96.7%) |
| 260 | 2026-01-17 | test default variable values in appender-ref ref attribute | 430 (83.8%) | 7325 (87.2%) | 8810 (93.5%) | 3994 (96.7%) |
| 261 | 2026-01-17 | restrict object creation to expected supertype | 430 (83.8%) | 7326 (87.2%) | 8807 (93.5%) | 3994 (96.7%) |
| 278 | 2026-01-28 | Configuration error totalSizeCap is smaller than maxFileSize is unnecessary when using compressed archive files issues/1007 | 430 (83.8%) | 7324 (87.2%) | 8804 (93.5%) | 3994 (96.7%) |
| 281 | 2026-01-29 | refactor file change scanning for clarity | 430 (83.8%) | 7324 (87.2%) | 8766 (93.0%) | 3976 (96.2%) |
| 299 | 2026-02-05 | appender names of references not subject to substitution | 430 (83.8%) | 7324 (87.2%) | 8758 (93.0%) | 3976 (96.2%) |
| 300 | 2026-02-05 | fix NPE as reported in issues/1014 | 430 (83.8%) | 7324 (87.2%) | 8758 (93.0%) | 3976 (96.2%) |
