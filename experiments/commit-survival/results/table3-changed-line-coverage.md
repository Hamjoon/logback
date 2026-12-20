# Table 3. Changed-line coverage

Coverage is the union over every group method executed at the index, passing or failing. "Passing only" restricts the union to methods passing at the index. Changed-line coordinates are the post-image added/modified lines. Build failures and missing coverage remain unavailable.

## All files

| Index | Subject | Executable lines | Dev covered | Ouédraogo covered | KTester covered | TestPilot covered | Dev passing only | Ouédraogo passing only | KTester passing only | TestPilot passing only | Dev broken | Ouédraogo broken | KTester broken | TestPilot broken |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 4 | fix missing deseialization filter init call, enable commented out test case | 1 | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 7 | fix typo, make ArchiveRemoverRunnable inner class  protected | 2 | 2 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 2 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 15 |  deprecated OptionHelper.isNullOrEmpty method and replaced by OptionHelper.isNullOrEmptyOrAllSpaces | 50 | 21 (42.0%) | 32 (64.0%) | 36 (72.0%) | 36 (72.0%) | 21 (42.0%) | 32 (64.0%) | 36 (72.0%) | 36 (72.0%) | 0 | 0 | 0 | 0 |
| 16 | allow enabling/disabling of output fields in JsonEncoder | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 17 | fix issues/779 using Multi-Release jar | 4 | 2 (50.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 2 (50.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 2 | 0 |
| 21 | extract AggregationAssessor class from PropertyGetter | 84 | 64 (76.2%) | 38 (45.2%) | 40 (47.6%) | 12 (14.3%) | 64 (76.2%) | 38 (45.2%) | 40 (47.6%) | 12 (14.3%) | 17 | 1 | 24 | 0 |
| 24 | move 'capitalizeFirstLetter' method to StringUtil | 5 | 4 (80.0%) | 4 (80.0%) | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 4 (80.0%) | 4 (80.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 25 | mark some methods public, more defensive code | 8 | 2 (25.0%) | 2 (25.0%) | 2 (25.0%) | 0 (0.0%) | 2 (25.0%) | 2 (25.0%) | 2 (25.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 28 | refactoring Property* related code | 64 | 16 (25.0%) | 35 (54.7%) | 34 (53.1%) | 45 (70.3%) | 16 (25.0%) | 35 (54.7%) | 31 (48.4%) | 45 (70.3%) | 11 | 555 | 39 | 17 |
| 29 | introduce ContextAwarePropertyContainer, corresponding refactorings | 19 | 2 (10.5%) | 2 (10.5%) | 2 (10.5%) | 7 (36.8%) | 2 (10.5%) | 2 (10.5%) | 2 (10.5%) | 7 (36.8%) | 0 | 37 | 17 | 8 |
| 30 | more fine tuning of propertyModelHandler and co | 87 | 1 (1.1%) | 1 (1.1%) | 2 (2.3%) | 34 (39.1%) | 1 (1.1%) | 1 (1.1%) | 2 (2.3%) | 34 (39.1%) | 0 | 0 | 0 | 1 |
| 31 | more internal changes and refactorings | 2 | 1 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 35 | add NoAutoStartUtil.shouldBeStarted method | 4 | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 6 | 1 | 5 |
| 38 | fix /issues/785 | 4 | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 40 | start work on 1.5.4-SNAPSHOT | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 41 | StatusPrinter2 replaces StatusPrinter | 75 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 43 | better reports in TimeBasedArchiveRemover | 14 | 12 (85.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 12 (85.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 44 | add an instance version of StatusPrinter | 11 | 5 (45.5%) | 2 (18.2%) | 9 (81.8%) | 10 (90.9%) | 5 (45.5%) | 2 (18.2%) | 9 (81.8%) | 10 (90.9%) | 0 | 0 | 9 | 2 |
| 48 | fix LOGBACK-1767 | 14 | 10 (71.4%) | 3 (21.4%) | 8 (57.1%) | 4 (28.6%) | 10 (71.4%) | 3 (21.4%) | 8 (57.1%) | 4 (28.6%) | 0 | 0 | 0 | 0 |
| 54 | migrate IncludeAction code to IncludeModelHandler, LOGBACK-1746 | 134 | 18 (13.4%) | 0 (0.0%) | 6 (4.5%) | 3 (2.2%) | 18 (13.4%) | 0 (0.0%) | 6 (4.5%) | 3 (2.2%) | 0 | 1 | 39 | 18 |
| 55 | fix IncludeActionTest | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 57 | Search for @NoAutoStart annotations in ancestor hierarchy, implemented interfaces and meta-annotations (#531) | 21 | 12 (57.1%) | 19 (90.5%) | 17 (81.0%) | 13 (61.9%) | 12 (57.1%) | 19 (90.5%) | 13 (61.9%) | 13 (61.9%) | 0 | 4 | 1 | 0 |
| 58 | remove support for metaannotations for NoAutoStart annotation | 3 | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 64 | fix issues/805 i.e. LOGBACK-1768, included file with inner conditional | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 73 | ongoing work on ConversionRule support | 66 | 10 (15.2%) | 18 (27.3%) | 16 (24.2%) | 17 (25.8%) | 6 (9.1%) | 18 (27.3%) | 15 (22.7%) | 17 (25.8%) | 2 | 0 | 9 | 6 |
| 77 | migrate conversionWord to model based configuration, add MaskedKeyValuePairConverter | 14 | 0 (0.0%) | 9 (64.3%) | 0 (0.0%) | 10 (71.4%) | 0 (0.0%) | 3 (21.4%) | 0 (0.0%) | 0 (0.0%) | 0 | 9 | 7 | 4 |
| 80 | add test in relation to variable subsitions for levels, report substitions, LOGBACK-1519 | 4 | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 81 | extract constants for property keys | 7 | 0 (0.0%) | 0 (0.0%) | 6 (85.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 6 (85.7%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 83 | fix race condition reported in LOGBACK-1362 | 7 | 5 (71.4%) | 4 (57.1%) | 7 (100.0%) | 7 (100.0%) | 5 (71.4%) | 4 (57.1%) | 7 (100.0%) | 7 (100.0%) | 0 | 0 | 3 | 2 |
| 86 | only one shutdown hooks allowed, locks during LoggerContext.stop operation, fixes LOGBACK-1551 | 25 | 8 (32.0%) | 1 (4.0%) | 3 (12.0%) | 3 (12.0%) | 8 (32.0%) | 1 (4.0%) | 3 (12.0%) | 3 (12.0%) | 0 | 64 | 21 | 3 |
| 92 | moving to counter based file size computation instead of calling file.length() | 22 | 4 (18.2%) | 3 (13.6%) | 9 (40.9%) | 4 (18.2%) | 4 (18.2%) | 3 (13.6%) | 9 (40.9%) | 4 (18.2%) | 27 | 13 | 30 | 6 |
| 93 | further work on counter-based file size computation instead of periodically calling file.length() | 15 | 10 (66.7%) | 0 (0.0%) | 5 (33.3%) | 2 (13.3%) | 10 (66.7%) | 0 (0.0%) | 5 (33.3%) | 2 (13.3%) | 0 | 0 | 0 | 0 |
| 95 | adding a simplified PropertyConfigurator | 1 | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 97 | further progress on PropertyConfigurator | 103 | 0 (0.0%) | 14 (13.6%) | 14 (13.6%) | 17 (16.5%) | 0 (0.0%) | 14 (13.6%) | 14 (13.6%) | 14 (13.6%) | 0 | 8 | 8 | 7 |
| 98 | reloadable properties configuration | 38 | 8 (21.1%) | 0 (0.0%) | 18 (47.4%) | 18 (47.4%) | 8 (21.1%) | 0 (0.0%) | 18 (47.4%) | 18 (47.4%) | 6 | 55 | 36 | 0 |
| 100 | faster test for propertyConfigurator reloading | 2 | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 0 | 1 | 0 | 0 |
| 107 | skip email sent termination test on MacOs | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 110 | check for Mac OS X | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 117 | fix issues/861 | 3 | 2 (66.7%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 2 (66.7%) | 2 (66.7%) | 2 (66.7%) | 0 (0.0%) | 0 | 3 | 2 | 2 |
| 121 | fix writing the header for RollingFileAppender (#862) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 122 | minor changes in RollingFileAppenderTest | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 123 | adding http scan capability, had to move tests | 159 | 8 (5.0%) | 1 (0.6%) | 26 (16.4%) | 26 (16.4%) | 8 (5.0%) | 1 (0.6%) | 26 (16.4%) | 26 (16.4%) | 0 | 0 | 1 | 0 |
| 129 | minor refactorings to allow ConfigurationModelHandlerFull and PropertiesConfiguratorModelHandler funtionality to be invoked/called by logback-tyler | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 132 | refactorings in support of logback-tyler | 19 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 133 | allow for InsertFromJNDIModelHandler to be callable from logback-tyler | 7 | 0 (0.0%) | 0 (0.0%) | 7 (100.0%) | 4 (57.1%) | 0 (0.0%) | 0 (0.0%) | 6 (85.7%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 139 | fix issues/879 | 13 | 7 (53.8%) | 4 (30.8%) | 0 (0.0%) | 0 (0.0%) | 7 (53.8%) | 4 (30.8%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 142 | migrate to instance supplier instead of class name | 35 | 9 (25.7%) | 9 (25.7%) | 10 (28.6%) | 9 (25.7%) | 9 (25.7%) | 9 (25.7%) | 10 (28.6%) | 9 (25.7%) | 24 | 13 | 173 | 25 |
| 144 | rename getDefaultConverterMap as getDefaultConverterSupplierMap, add getDefaultConverterMap method returning  Map<String, String> to ensure backward compatibility | 17 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 145 | added info status statement regarding logging on the console | 2 | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 146 | minor refactoring | 1 | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 147 | minor rewording | 2 | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 148 | ThreadPoolExecutor now uses LinkedBlockingQueue instead of SynchronousQueue. See comments in the code. | 6 | 5 (83.3%) | 6 (100.0%) | 6 (100.0%) | 6 (100.0%) | 5 (83.3%) | 6 (100.0%) | 6 (100.0%) | 6 (100.0%) | 0 | 6 | 2 | 5 |
| 151 | prevent Server-Side Request Forgery (SSRF) attacks by ignoring external DTD files in DOCTYPE | 8 | 1 (12.5%) | 0 (0.0%) | 3 (37.5%) | 2 (25.0%) | 1 (12.5%) | 0 (0.0%) | 3 (37.5%) | 2 (25.0%) | 0 | 1 | 0 | 0 |
| 156 | fix incompatibile change, Spring-Boot issue 885 | 18 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 160 | check that logback-classic and logback-core are identical | 2 | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 3 | 0 | 1 |
| 164 | fix issues/860 | 5 | 5 (100.0%) | 0 (0.0%) | 1 (20.0%) | 1 (20.0%) | 5 (100.0%) | 0 (0.0%) | 1 (20.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 173 | fix issues/753 for the second time | 6 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 183 | introduce strategy based compression | 80 | 57 (71.2%) | 0 (0.0%) | 54 (67.5%) | 35 (43.8%) | 57 (71.2%) | 0 (0.0%) | 54 (67.5%) | 35 (43.8%) | 0 | 34 | 11 | 0 |
| 184 | add xz compression support with tests | 36 | 2 (5.6%) | 1 (2.8%) | 2 (5.6%) | 2 (5.6%) | 2 (5.6%) | 1 (2.8%) | 2 (5.6%) | 2 (5.6%) | 0 | 0 | 0 | 0 |
| 185 | add support for XZ compression | 4 | 2 (50.0%) | 1 (25.0%) | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 1 (25.0%) | 2 (50.0%) | 2 (50.0%) | 0 | 0 | 0 | 0 |
| 186 | If compression mode is XZ but the XZ library is missing, then fallback to GZ compression. | 29 | 12 (41.4%) | 6 (20.7%) | 10 (34.5%) | 12 (41.4%) | 12 (41.4%) | 6 (20.7%) | 10 (34.5%) | 12 (41.4%) | 0 | 0 | 3 | 3 |
| 190 | slighltly better configuration watch list reporting | 9 | 0 (0.0%) | 0 (0.0%) | 6 (66.7%) | 4 (44.4%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 6 | 2 |
| 192 | logback-core: fix spelling errors (#956) | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 193 | disallow new in if condition attribute in config files | 5 | 0 (0.0%) | 0 (0.0%) | 2 (40.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 2 (40.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 194 | ViewStatusMessagesServlet requires method POST for button 'Clear' (#971) | 1 | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 195 | soften warning on using ConsoleAppender | 1 | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 204 | provide an alternative to Janino based conditional configuration processing - Part 1 | 66 | 0 (0.0%) | 0 (0.0%) | 8 (12.1%) | 2 (3.0%) | 0 (0.0%) | 0 (0.0%) | 7 (10.6%) | 0 (0.0%) | 0 | 0 | 1 | 1 |
| 205 |     provide an alternative to Janino based conditional configuration processing - Part 2 | 39 | 0 (0.0%) | 0 (0.0%) | 5 (12.8%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 5 (12.8%) | 0 (0.0%) | 0 | 4 | 0 | 2 |
| 206 | provide an alternative to Janino based conditional configuration processing - Part 3 | 5 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 207 | provide an alternative to Janino based conditional configuration processing - Part 4 | 38 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 212 | improved GZ compression | 4 | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 213 | revert to while read loop | 5 | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 214 | minor improvements | 4 | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 1 | 0 | 0 |
| 215 | drop BufferedInputStream to avoid axtra memory copies | 5 | 3 (60.0%) | 0 (0.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 0 (0.0%) | 3 (60.0%) | 3 (60.0%) | 0 | 1 | 0 | 0 |
| 216 | add support for parameterized unit tests | 9 | 6 (66.7%) | 1 (11.1%) | 5 (55.6%) | 2 (22.2%) | 6 (66.7%) | 1 (11.1%) | 5 (55.6%) | 2 (22.2%) | 0 | 0 | 0 | 0 |
| 223 | most subclasses of UnsynchronizedAppenderBase do not need a reentry guard | 30 | 19 (63.3%) | 19 (63.3%) | 19 (63.3%) | 19 (63.3%) | 19 (63.3%) | 19 (63.3%) | 19 (63.3%) | 19 (63.3%) | 0 | 5 | 5 | 0 |
| 234 | use a slightly more sophisticated guard for printing status messages | 44 | 21 (47.7%) | 27 (61.4%) | 13 (29.5%) | 22 (50.0%) | 21 (47.7%) | 27 (61.4%) | 13 (29.5%) | 22 (50.0%) | 0 | 10 | 10 | 0 |
| 237 | fix status printing of variable substitution when the variable name contains any of the strings "password" or "secret" or "confidential" | 13 | 1 (7.7%) | 8 (61.5%) | 11 (84.6%) | 10 (76.9%) | 1 (7.7%) | 8 (61.5%) | 11 (84.6%) | 10 (76.9%) | 0 | 0 | 0 | 0 |
| 241 | in response to issues/959, collision detection is now done by FileCollisionAnalyser and not within File*Appender in start() | 72 | 7 (9.7%) | 3 (4.2%) | 7 (9.7%) | 7 (9.7%) | 7 (9.7%) | 3 (4.2%) | 7 (9.7%) | 5 (6.9%) | 6 | 1 | 35 | 12 |
| 244 | better to use BufferedOutputStream during ZIP and XZ compression, especially for non-Linux environments | 2 | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 0 | 0 | 0 | 0 |
| 247 | added ExpressionPropertyCondition capable of parsing logical expressions on properties | 200 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 248 | minor changes in ExpressionPropertyCondition | 32 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 249 | ExpressionPropertyCondition constructor should be public | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 253 | Move the artifact version checking code to VersionUtil in logback-core. | 50 | 0 (0.0%) | 11 (22.0%) | 11 (22.0%) | 11 (22.0%) | 0 (0.0%) | 11 (22.0%) | 11 (22.0%) | 11 (22.0%) | 0 | 0 | 0 | 0 |
| 254 | check for undeclared by referenced appenders | 33 | 1 (3.0%) | 0 (0.0%) | 5 (15.2%) | 2 (6.1%) | 1 (3.0%) | 0 (0.0%) | 5 (15.2%) | 2 (6.1%) | 0 | 60 | 15 | 3 |
| 260 | test default variable values in appender-ref ref attribute | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 261 | restrict object creation to expected supertype | 52 | 38 (73.1%) | 0 (0.0%) | 23 (44.2%) | 0 (0.0%) | 37 (71.2%) | 0 (0.0%) | 23 (44.2%) | 0 (0.0%) | 0 | 0 | 3 | 0 |
| 266 | Do not use javax.naming namespace in the catch block, so that Logback can be used without requiring the javax.naming module (#1004) | 1 | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 267 | version information is self declared by modules. | 28 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 268 | modify VersionCheckTest to use logback-core 1.5.25 | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 269 | move VersionUtil.getCoreVersionBySelfDeclaredProperties to CoreVersionUtil | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 270 | refactoring based on usage in logback-access | 8 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 278 | Configuration error totalSizeCap is smaller than maxFileSize is unnecessary when using compressed archive files issues/1007 | 4 | 0 (0.0%) | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 1 (25.0%) | 0 | 2 | 3 | 0 |
| 281 | refactor file change scanning for clarity | 55 | 6 (10.9%) | 1 (1.8%) | 7 (12.7%) | 8 (14.5%) | 6 (10.9%) | 1 (1.8%) | 7 (12.7%) | 8 (14.5%) | 0 | 0 | 38 | 18 |
| 287 | fix missing MDC transmission in SocketAppender. Fixes issues/1010 | 2 | 0 (0.0%) | 0 (0.0%) | 1 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (50.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 296 | add scanStr field to PropertiesConfiguratorAction, refactor ResourceAction | 24 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (4.2%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 297 | fix issues/1016 | 10 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 299 | appender names of references not subject to substitution | 5 | 0 (0.0%) | 0 (0.0%) | 1 (20.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 8 | 0 |
| 300 | fix NPE as reported in issues/1014 | 4 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| Total | Common measured commits | 2248 | 456 (20.3%) | 319 (14.2%) | 530 (23.6%) | 468 (20.8%) | 451 (20.1%) | 311 (13.8%) | 511 (22.7%) | 436 (19.4%) | 93 | 903 | 562 | 153 |

## Scope files

| Index | Subject | Executable lines | Dev covered | Ouédraogo covered | KTester covered | TestPilot covered | Dev passing only | Ouédraogo passing only | KTester passing only | TestPilot passing only | Dev broken | Ouédraogo broken | KTester broken | TestPilot broken |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 4 | fix missing deseialization filter init call, enable commented out test case | 1 | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 7 | fix typo, make ArchiveRemoverRunnable inner class  protected | 2 | 2 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 2 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 15 |  deprecated OptionHelper.isNullOrEmpty method and replaced by OptionHelper.isNullOrEmptyOrAllSpaces | 49 | 21 (42.9%) | 32 (65.3%) | 36 (73.5%) | 36 (73.5%) | 21 (42.9%) | 32 (65.3%) | 36 (73.5%) | 36 (73.5%) | 0 | 0 | 0 | 0 |
| 17 | fix issues/779 using Multi-Release jar | 4 | 2 (50.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 2 (50.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 2 | 0 |
| 21 | extract AggregationAssessor class from PropertyGetter | 12 | 11 (91.7%) | 9 (75.0%) | 11 (91.7%) | 6 (50.0%) | 11 (91.7%) | 9 (75.0%) | 11 (91.7%) | 6 (50.0%) | 17 | 1 | 24 | 0 |
| 24 | move 'capitalizeFirstLetter' method to StringUtil | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 28 | refactoring Property* related code | 16 | 4 (25.0%) | 6 (37.5%) | 6 (37.5%) | 7 (43.8%) | 4 (25.0%) | 6 (37.5%) | 6 (37.5%) | 7 (43.8%) | 11 | 555 | 39 | 17 |
| 29 | introduce ContextAwarePropertyContainer, corresponding refactorings | 4 | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 3 (75.0%) | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 3 (75.0%) | 0 | 37 | 17 | 8 |
| 30 | more fine tuning of propertyModelHandler and co | 5 | 0 (0.0%) | 1 (20.0%) | 1 (20.0%) | 4 (80.0%) | 0 (0.0%) | 1 (20.0%) | 1 (20.0%) | 4 (80.0%) | 0 | 0 | 0 | 1 |
| 31 | more internal changes and refactorings | 2 | 1 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 35 | add NoAutoStartUtil.shouldBeStarted method | 4 | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 6 | 1 | 5 |
| 38 | fix /issues/785 | 4 | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 43 | better reports in TimeBasedArchiveRemover | 14 | 12 (85.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 12 (85.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 44 | add an instance version of StatusPrinter | 11 | 5 (45.5%) | 2 (18.2%) | 9 (81.8%) | 10 (90.9%) | 5 (45.5%) | 2 (18.2%) | 9 (81.8%) | 10 (90.9%) | 0 | 0 | 9 | 2 |
| 48 | fix LOGBACK-1767 | 14 | 10 (71.4%) | 3 (21.4%) | 8 (57.1%) | 4 (28.6%) | 10 (71.4%) | 3 (21.4%) | 8 (57.1%) | 4 (28.6%) | 0 | 0 | 0 | 0 |
| 54 | migrate IncludeAction code to IncludeModelHandler, LOGBACK-1746 | 29 | 18 (62.1%) | 0 (0.0%) | 6 (20.7%) | 3 (10.3%) | 18 (62.1%) | 0 (0.0%) | 6 (20.7%) | 3 (10.3%) | 0 | 1 | 39 | 18 |
| 57 | Search for @NoAutoStart annotations in ancestor hierarchy, implemented interfaces and meta-annotations (#531) | 21 | 12 (57.1%) | 19 (90.5%) | 17 (81.0%) | 13 (61.9%) | 12 (57.1%) | 19 (90.5%) | 13 (61.9%) | 13 (61.9%) | 0 | 4 | 1 | 0 |
| 58 | remove support for metaannotations for NoAutoStart annotation | 3 | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 64 | fix issues/805 i.e. LOGBACK-1768, included file with inner conditional | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 73 | ongoing work on ConversionRule support | 34 | 10 (29.4%) | 18 (52.9%) | 16 (47.1%) | 17 (50.0%) | 6 (17.6%) | 18 (52.9%) | 15 (44.1%) | 17 (50.0%) | 2 | 0 | 9 | 6 |
| 77 | migrate conversionWord to model based configuration, add MaskedKeyValuePairConverter | 13 | 0 (0.0%) | 9 (69.2%) | 0 (0.0%) | 10 (76.9%) | 0 (0.0%) | 3 (23.1%) | 0 (0.0%) | 0 (0.0%) | 0 | 9 | 7 | 4 |
| 80 | add test in relation to variable subsitions for levels, report substitions, LOGBACK-1519 | 4 | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 81 | extract constants for property keys | 7 | 0 (0.0%) | 0 (0.0%) | 6 (85.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 6 (85.7%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 83 | fix race condition reported in LOGBACK-1362 | 7 | 5 (71.4%) | 4 (57.1%) | 7 (100.0%) | 7 (100.0%) | 5 (71.4%) | 4 (57.1%) | 7 (100.0%) | 7 (100.0%) | 0 | 0 | 3 | 2 |
| 86 | only one shutdown hooks allowed, locks during LoggerContext.stop operation, fixes LOGBACK-1551 | 24 | 8 (33.3%) | 1 (4.2%) | 3 (12.5%) | 3 (12.5%) | 8 (33.3%) | 1 (4.2%) | 3 (12.5%) | 3 (12.5%) | 0 | 64 | 21 | 3 |
| 92 | moving to counter based file size computation instead of calling file.length() | 5 | 4 (80.0%) | 3 (60.0%) | 5 (100.0%) | 4 (80.0%) | 4 (80.0%) | 3 (60.0%) | 5 (100.0%) | 4 (80.0%) | 27 | 13 | 30 | 6 |
| 93 | further work on counter-based file size computation instead of periodically calling file.length() | 15 | 10 (66.7%) | 0 (0.0%) | 5 (33.3%) | 2 (13.3%) | 10 (66.7%) | 0 (0.0%) | 5 (33.3%) | 2 (13.3%) | 0 | 0 | 0 | 0 |
| 97 | further progress on PropertyConfigurator | 3 | 0 (0.0%) | 1 (33.3%) | 1 (33.3%) | 2 (66.7%) | 0 (0.0%) | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 0 | 8 | 8 | 7 |
| 98 | reloadable properties configuration | 38 | 8 (21.1%) | 0 (0.0%) | 18 (47.4%) | 18 (47.4%) | 8 (21.1%) | 0 (0.0%) | 18 (47.4%) | 18 (47.4%) | 6 | 55 | 36 | 0 |
| 100 | faster test for propertyConfigurator reloading | 2 | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 0 | 1 | 0 | 0 |
| 107 | skip email sent termination test on MacOs | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 110 | check for Mac OS X | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 117 | fix issues/861 | 3 | 2 (66.7%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 2 (66.7%) | 2 (66.7%) | 2 (66.7%) | 0 (0.0%) | 0 | 3 | 2 | 2 |
| 121 | fix writing the header for RollingFileAppender (#862) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 123 | adding http scan capability, had to move tests | 68 | 8 (11.8%) | 1 (1.5%) | 26 (38.2%) | 26 (38.2%) | 8 (11.8%) | 1 (1.5%) | 26 (38.2%) | 26 (38.2%) | 0 | 0 | 1 | 0 |
| 133 | allow for InsertFromJNDIModelHandler to be callable from logback-tyler | 7 | 0 (0.0%) | 0 (0.0%) | 7 (100.0%) | 4 (57.1%) | 0 (0.0%) | 0 (0.0%) | 6 (85.7%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 139 | fix issues/879 | 13 | 7 (53.8%) | 4 (30.8%) | 0 (0.0%) | 0 (0.0%) | 7 (53.8%) | 4 (30.8%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 142 | migrate to instance supplier instead of class name | 22 | 9 (40.9%) | 9 (40.9%) | 10 (45.5%) | 9 (40.9%) | 9 (40.9%) | 9 (40.9%) | 10 (45.5%) | 9 (40.9%) | 24 | 13 | 173 | 25 |
| 144 | rename getDefaultConverterMap as getDefaultConverterSupplierMap, add getDefaultConverterMap method returning  Map<String, String> to ensure backward compatibility | 17 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 145 | added info status statement regarding logging on the console | 2 | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 146 | minor refactoring | 1 | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 147 | minor rewording | 2 | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 148 | ThreadPoolExecutor now uses LinkedBlockingQueue instead of SynchronousQueue. See comments in the code. | 6 | 5 (83.3%) | 6 (100.0%) | 6 (100.0%) | 6 (100.0%) | 5 (83.3%) | 6 (100.0%) | 6 (100.0%) | 6 (100.0%) | 0 | 6 | 2 | 5 |
| 151 | prevent Server-Side Request Forgery (SSRF) attacks by ignoring external DTD files in DOCTYPE | 8 | 1 (12.5%) | 0 (0.0%) | 3 (37.5%) | 2 (25.0%) | 1 (12.5%) | 0 (0.0%) | 3 (37.5%) | 2 (25.0%) | 0 | 1 | 0 | 0 |
| 156 | fix incompatibile change, Spring-Boot issue 885 | 16 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 160 | check that logback-classic and logback-core are identical | 2 | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 3 | 0 | 1 |
| 164 | fix issues/860 | 4 | 4 (100.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 4 (100.0%) | 0 (0.0%) | 1 (25.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 173 | fix issues/753 for the second time | 6 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 183 | introduce strategy based compression | 10 | 8 (80.0%) | 0 (0.0%) | 8 (80.0%) | 6 (60.0%) | 8 (80.0%) | 0 (0.0%) | 8 (80.0%) | 6 (60.0%) | 0 | 34 | 11 | 0 |
| 184 | add xz compression support with tests | 11 | 1 (9.1%) | 0 (0.0%) | 1 (9.1%) | 1 (9.1%) | 1 (9.1%) | 0 (0.0%) | 1 (9.1%) | 1 (9.1%) | 0 | 0 | 0 | 0 |
| 185 | add support for XZ compression | 3 | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 1 (33.3%) | 0 | 0 | 0 | 0 |
| 186 | If compression mode is XZ but the XZ library is missing, then fallback to GZ compression. | 26 | 9 (34.6%) | 3 (11.5%) | 7 (26.9%) | 9 (34.6%) | 9 (34.6%) | 3 (11.5%) | 7 (26.9%) | 9 (34.6%) | 0 | 0 | 3 | 3 |
| 190 | slighltly better configuration watch list reporting | 9 | 0 (0.0%) | 0 (0.0%) | 6 (66.7%) | 4 (44.4%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 6 | 2 |
| 192 | logback-core: fix spelling errors (#956) | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 193 | disallow new in if condition attribute in config files | 5 | 0 (0.0%) | 0 (0.0%) | 2 (40.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 2 (40.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 194 | ViewStatusMessagesServlet requires method POST for button 'Clear' (#971) | 1 | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 195 | soften warning on using ConsoleAppender | 1 | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 204 | provide an alternative to Janino based conditional configuration processing - Part 1 | 13 | 0 (0.0%) | 0 (0.0%) | 8 (61.5%) | 2 (15.4%) | 0 (0.0%) | 0 (0.0%) | 7 (53.8%) | 0 (0.0%) | 0 | 0 | 1 | 1 |
| 205 |     provide an alternative to Janino based conditional configuration processing - Part 2 | 5 | 0 (0.0%) | 0 (0.0%) | 5 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 5 (100.0%) | 0 (0.0%) | 0 | 4 | 0 | 2 |
| 214 | minor improvements | 3 | 2 (66.7%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 2 (66.7%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 1 | 0 | 0 |
| 216 | add support for parameterized unit tests | 9 | 6 (66.7%) | 1 (11.1%) | 5 (55.6%) | 2 (22.2%) | 6 (66.7%) | 1 (11.1%) | 5 (55.6%) | 2 (22.2%) | 0 | 0 | 0 | 0 |
| 223 | most subclasses of UnsynchronizedAppenderBase do not need a reentry guard | 10 | 9 (90.0%) | 9 (90.0%) | 9 (90.0%) | 9 (90.0%) | 9 (90.0%) | 9 (90.0%) | 9 (90.0%) | 9 (90.0%) | 0 | 5 | 5 | 0 |
| 234 | use a slightly more sophisticated guard for printing status messages | 4 | 3 (75.0%) | 4 (100.0%) | 2 (50.0%) | 4 (100.0%) | 3 (75.0%) | 4 (100.0%) | 2 (50.0%) | 4 (100.0%) | 0 | 10 | 10 | 0 |
| 237 | fix status printing of variable substitution when the variable name contains any of the strings "password" or "secret" or "confidential" | 6 | 1 (16.7%) | 3 (50.0%) | 6 (100.0%) | 6 (100.0%) | 1 (16.7%) | 3 (50.0%) | 6 (100.0%) | 6 (100.0%) | 0 | 0 | 0 | 0 |
| 241 | in response to issues/959, collision detection is now done by FileCollisionAnalyser and not within File*Appender in start() | 28 | 7 (25.0%) | 3 (10.7%) | 7 (25.0%) | 7 (25.0%) | 7 (25.0%) | 3 (10.7%) | 7 (25.0%) | 5 (17.9%) | 6 | 1 | 35 | 12 |
| 253 | Move the artifact version checking code to VersionUtil in logback-core. | 1 | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 254 | check for undeclared by referenced appenders | 16 | 1 (6.2%) | 0 (0.0%) | 5 (31.2%) | 2 (12.5%) | 1 (6.2%) | 0 (0.0%) | 5 (31.2%) | 2 (12.5%) | 0 | 60 | 15 | 3 |
| 261 | restrict object creation to expected supertype | 52 | 38 (73.1%) | 0 (0.0%) | 23 (44.2%) | 0 (0.0%) | 37 (71.2%) | 0 (0.0%) | 23 (44.2%) | 0 (0.0%) | 0 | 0 | 3 | 0 |
| 266 | Do not use javax.naming namespace in the catch block, so that Logback can be used without requiring the javax.naming module (#1004) | 1 | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 278 | Configuration error totalSizeCap is smaller than maxFileSize is unnecessary when using compressed archive files issues/1007 | 4 | 0 (0.0%) | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 1 (25.0%) | 0 | 2 | 3 | 0 |
| 281 | refactor file change scanning for clarity | 42 | 6 (14.3%) | 1 (2.4%) | 7 (16.7%) | 8 (19.0%) | 6 (14.3%) | 1 (2.4%) | 7 (16.7%) | 8 (19.0%) | 0 | 0 | 38 | 18 |
| 287 | fix missing MDC transmission in SocketAppender. Fixes issues/1010 | 2 | 0 (0.0%) | 0 (0.0%) | 1 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (50.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 296 | add scanStr field to PropertiesConfiguratorAction, refactor ResourceAction | 11 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 297 | fix issues/1016 | 10 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 299 | appender names of references not subject to substitution | 5 | 0 (0.0%) | 0 (0.0%) | 1 (20.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 8 | 0 |
| Total | Common measured commits | 823 | 289 (35.1%) | 189 (23.0%) | 350 (42.5%) | 292 (35.5%) | 284 (34.5%) | 181 (22.0%) | 334 (40.6%) | 263 (32.0%) | 93 | 898 | 562 | 153 |

## Other files

| Index | Subject | Executable lines | Dev covered | Ouédraogo covered | KTester covered | TestPilot covered | Dev passing only | Ouédraogo passing only | KTester passing only | TestPilot passing only | Dev broken | Ouédraogo broken | KTester broken | TestPilot broken |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 15 |  deprecated OptionHelper.isNullOrEmpty method and replaced by OptionHelper.isNullOrEmptyOrAllSpaces | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 16 | allow enabling/disabling of output fields in JsonEncoder | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 21 | extract AggregationAssessor class from PropertyGetter | 72 | 53 (73.6%) | 29 (40.3%) | 29 (40.3%) | 6 (8.3%) | 53 (73.6%) | 29 (40.3%) | 29 (40.3%) | 6 (8.3%) | 17 | 1 | 24 | 0 |
| 24 | move 'capitalizeFirstLetter' method to StringUtil | 4 | 3 (75.0%) | 3 (75.0%) | 3 (75.0%) | 0 (0.0%) | 3 (75.0%) | 3 (75.0%) | 3 (75.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 25 | mark some methods public, more defensive code | 8 | 2 (25.0%) | 2 (25.0%) | 2 (25.0%) | 0 (0.0%) | 2 (25.0%) | 2 (25.0%) | 2 (25.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 28 | refactoring Property* related code | 48 | 12 (25.0%) | 29 (60.4%) | 28 (58.3%) | 38 (79.2%) | 12 (25.0%) | 29 (60.4%) | 25 (52.1%) | 38 (79.2%) | 11 | 555 | 39 | 17 |
| 29 | introduce ContextAwarePropertyContainer, corresponding refactorings | 15 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 4 (26.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 4 (26.7%) | 0 | 37 | 17 | 8 |
| 30 | more fine tuning of propertyModelHandler and co | 82 | 1 (1.2%) | 0 (0.0%) | 1 (1.2%) | 30 (36.6%) | 1 (1.2%) | 0 (0.0%) | 1 (1.2%) | 30 (36.6%) | 0 | 0 | 0 | 1 |
| 40 | start work on 1.5.4-SNAPSHOT | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 41 | StatusPrinter2 replaces StatusPrinter | 75 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 54 | migrate IncludeAction code to IncludeModelHandler, LOGBACK-1746 | 105 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 39 | 18 |
| 55 | fix IncludeActionTest | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 73 | ongoing work on ConversionRule support | 32 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 2 | 0 | 9 | 6 |
| 77 | migrate conversionWord to model based configuration, add MaskedKeyValuePairConverter | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 9 | 7 | 4 |
| 86 | only one shutdown hooks allowed, locks during LoggerContext.stop operation, fixes LOGBACK-1551 | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 64 | 21 | 3 |
| 92 | moving to counter based file size computation instead of calling file.length() | 17 | 0 (0.0%) | 0 (0.0%) | 4 (23.5%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 4 (23.5%) | 0 (0.0%) | 27 | 13 | 30 | 6 |
| 95 | adding a simplified PropertyConfigurator | 1 | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 97 | further progress on PropertyConfigurator | 100 | 0 (0.0%) | 13 (13.0%) | 13 (13.0%) | 15 (15.0%) | 0 (0.0%) | 13 (13.0%) | 13 (13.0%) | 13 (13.0%) | 0 | 8 | 8 | 7 |
| 122 | minor changes in RollingFileAppenderTest | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 123 | adding http scan capability, had to move tests | 91 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 1 | 0 |
| 129 | minor refactorings to allow ConfigurationModelHandlerFull and PropertiesConfiguratorModelHandler funtionality to be invoked/called by logback-tyler | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 132 | refactorings in support of logback-tyler | 19 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 142 | migrate to instance supplier instead of class name | 13 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 24 | 13 | 173 | 25 |
| 156 | fix incompatibile change, Spring-Boot issue 885 | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 164 | fix issues/860 | 1 | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 183 | introduce strategy based compression | 70 | 49 (70.0%) | 0 (0.0%) | 46 (65.7%) | 29 (41.4%) | 49 (70.0%) | 0 (0.0%) | 46 (65.7%) | 29 (41.4%) | 0 | 34 | 11 | 0 |
| 184 | add xz compression support with tests | 25 | 1 (4.0%) | 1 (4.0%) | 1 (4.0%) | 1 (4.0%) | 1 (4.0%) | 1 (4.0%) | 1 (4.0%) | 1 (4.0%) | 0 | 0 | 0 | 0 |
| 185 | add support for XZ compression | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 186 | If compression mode is XZ but the XZ library is missing, then fallback to GZ compression. | 3 | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 3 | 3 |
| 204 | provide an alternative to Janino based conditional configuration processing - Part 1 | 53 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 1 | 1 |
| 205 |     provide an alternative to Janino based conditional configuration processing - Part 2 | 34 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 4 | 0 | 2 |
| 206 | provide an alternative to Janino based conditional configuration processing - Part 3 | 5 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 207 | provide an alternative to Janino based conditional configuration processing - Part 4 | 38 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 212 | improved GZ compression | 4 | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 213 | revert to while read loop | 5 | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 0 (0.0%) | 4 (80.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 214 | minor improvements | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 1 | 0 | 0 |
| 215 | drop BufferedInputStream to avoid axtra memory copies | 5 | 3 (60.0%) | 0 (0.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 0 (0.0%) | 3 (60.0%) | 3 (60.0%) | 0 | 1 | 0 | 0 |
| 223 | most subclasses of UnsynchronizedAppenderBase do not need a reentry guard | 20 | 10 (50.0%) | 10 (50.0%) | 10 (50.0%) | 10 (50.0%) | 10 (50.0%) | 10 (50.0%) | 10 (50.0%) | 10 (50.0%) | 0 | 5 | 5 | 0 |
| 234 | use a slightly more sophisticated guard for printing status messages | 40 | 18 (45.0%) | 23 (57.5%) | 11 (27.5%) | 18 (45.0%) | 18 (45.0%) | 23 (57.5%) | 11 (27.5%) | 18 (45.0%) | 0 | 10 | 10 | 0 |
| 237 | fix status printing of variable substitution when the variable name contains any of the strings "password" or "secret" or "confidential" | 7 | 0 (0.0%) | 5 (71.4%) | 5 (71.4%) | 4 (57.1%) | 0 (0.0%) | 5 (71.4%) | 5 (71.4%) | 4 (57.1%) | 0 | 0 | 0 | 0 |
| 241 | in response to issues/959, collision detection is now done by FileCollisionAnalyser and not within File*Appender in start() | 44 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 6 | 1 | 35 | 12 |
| 244 | better to use BufferedOutputStream during ZIP and XZ compression, especially for non-Linux environments | 2 | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 1 (50.0%) | 0 (0.0%) | 1 (50.0%) | 1 (50.0%) | 0 | 0 | 0 | 0 |
| 247 | added ExpressionPropertyCondition capable of parsing logical expressions on properties | 200 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 248 | minor changes in ExpressionPropertyCondition | 32 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 249 | ExpressionPropertyCondition constructor should be public | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 253 | Move the artifact version checking code to VersionUtil in logback-core. | 49 | 0 (0.0%) | 10 (20.4%) | 10 (20.4%) | 10 (20.4%) | 0 (0.0%) | 10 (20.4%) | 10 (20.4%) | 10 (20.4%) | 0 | 0 | 0 | 0 |
| 254 | check for undeclared by referenced appenders | 17 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 60 | 15 | 3 |
| 260 | test default variable values in appender-ref ref attribute | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 1 | 0 | 0 |
| 267 | version information is self declared by modules. | 28 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 268 | modify VersionCheckTest to use logback-core 1.5.25 | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 269 | move VersionUtil.getCoreVersionBySelfDeclaredProperties to CoreVersionUtil | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 270 | refactoring based on usage in logback-access | 8 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 281 | refactor file change scanning for clarity | 13 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 38 | 18 |
| 296 | add scanStr field to PropertiesConfiguratorAction, refactor ResourceAction | 13 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (7.7%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 300 | fix NPE as reported in issues/1014 | 4 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| Total | Common measured commits | 1425 | 167 (11.7%) | 130 (9.1%) | 180 (12.6%) | 176 (12.4%) | 167 (11.7%) | 130 (9.1%) | 177 (12.4%) | 173 (12.1%) | 87 | 821 | 486 | 134 |

Production-change commits: 129. Commits with zero executable changed lines: 28. Commits without an executable-line measurement: 2.
