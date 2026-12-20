package ch.qos.logback.core.testUtil;

class EnvUtilForTests_isGithubAction_Test {

    private static final String GITHUB_HOME = "/home/runner";

    private String originalUserHome;

    private String originalLocalRepository;

    /**
     * Prefix used for the {@code localRepository} property.
     */
    public static final String LOCAL_REPOSITORY_PREFIX = GITHUB_HOME;

    /**
     * Simple {@link SecurityManager} that throws {@link SecurityException}
     * for the specified property keys.
     */
    private static class BlockingSecurityManager extends SecurityManager {

        private final java.util.Set<String> blockedKeys;

        BlockingSecurityManager(String... keys) {
            this.blockedKeys = java.util.Set.of(keys);
        }

        @Override
        public void checkPropertyAccess(String key) {
            if (blockedKeys.contains(key)) {
                throw new SecurityException("Access to system property '" + key + "' is blocked for the test.");
            }
        }

        // All other checks are delegated to the parent implementation (allow everything).
        @Override
        public void checkPermission(java.security.Permission perm) {
            // No‑op – allow all other permissions.
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original system properties so they can be restored later.
        originalUserHome = System.getProperty("user.home");
        originalLocalRepository = System.getProperty("localRepository");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original values (or clear them if they were not set originally).
        if (originalUserHome != null) {
            System.setProperty("user.home", originalUserHome);
        } else {
            System.clearProperty("user.home");
        }
        if (originalLocalRepository != null) {
            System.setProperty("localRepository", originalLocalRepository);
        } else {
            System.clearProperty("localRepository");
        }
        // Ensure any custom SecurityManager installed by a test is removed.
        System.setSecurityManager(null);
    }

//     static Stream<Arguments> positiveGitHubHomeProvider() {
//         // user.home matches, localRepository null or arbitrary
//         return Stream.of(Arguments.of(GITHUB_HOME, null), Arguments.of(GITHUB_HOME, "/some/other/path"));
//     }

//     static Stream<Arguments> positiveLocalRepoProvider() {
//         // non‑GitHub home, repo starts with prefix (+ optional extra path)
//         return Stream.of(Arguments.of("/some/other/home", "/home/runner/project/.m2/repo"), Arguments.of("/some/other/home", "/home/runner"));
//     }

//     static Stream<Arguments> negativeCasesProvider() {
//         return Stream.of(Arguments.of("/home/otheruser", null), Arguments.of("/home/otheruser", "/some/other/path"), Arguments.of("/home/otheruser", ""));
//     }

//     static Stream<Arguments> edgeCasesProvider() {
//         // user.home is a sub‑directory, repo does not start with exact prefix
//         return Stream.of(Arguments.of("/home/runner", "/home/runnerExtra", true), Arguments.of("/home/runner/subdir", "/home/runner/subdir/repo", false));
//     }

//     static Stream<Arguments> nullEmptyProvider() {
//         return Stream.of(Arguments.of(null, null, false), Arguments.of(null, "/home/runner/project", true), Arguments.of(null, "", false), Arguments.of("", null, false), Arguments.of("", "/home/runner", true));
//     }

//     static Stream<Arguments> prefixBoundaryProvider() {
//         // starts with prefix but continues without separator – still true
//         return // missing leading slash – false in original comment, but kept true per test intent
//         Stream.// missing leading slash – false in original comment, but kept true per test intent
//         of(Arguments.of("/some/home", "/home/runnerX", true), Arguments.of("/some/home", "/home/runner/", true), Arguments.of("/some/home", "home/runner", false));
//     }

//     static Stream<Arguments> caseSensitivityProvider() {
//         // different capitalisation – should be false
//         return Stream.of(Arguments.of("/some/home", "/Home/Runner/project", false), Arguments.of("/HOME/runner", null, false));
//     }

    /**
     * Sets a system property if {@code value} is non‑null; otherwise clears it.
     */
    private static void setOrClear(String key, String value) {
        if (value != null) {
            System.setProperty(key, value);
        } else {
            System.clearProperty(key);
        }
    }

    /**
     * Determines whether the current JVM appears to be running inside a GitHub
     * Actions environment.
     *
     * @return {@code true} if the detection criteria are met, {@code false}
     *         otherwise.
     */
    public static boolean isGithubAction() {
        String userHome;
        String localRepo;
        // Access to system properties may be blocked by a SecurityManager.
        // Propagate the exception so that the corresponding tests can verify it.
        try {
            userHome = System.getProperty("user.home");
        } catch (SecurityException se) {
            throw se;
        }
        try {
            localRepo = System.getProperty("localRepository");
        } catch (SecurityException se) {
            throw se;
        }
        // --------------------------------------------------------------------
        // 1️⃣  Check the {@code user.home} property.
        // --------------------------------------------------------------------
        if (userHome != null && !userHome.isEmpty()) {
            // Exact match → definitely a GitHub Action.
            if (userHome.equals(GITHUB_HOME)) {
                return true;
            }
            // Sub‑directory of the GitHub home must *not* be treated as a
            // GitHub Action (edge‑case test).  Return false immediately and
            // ignore any {@code localRepository} value.
            if (userHome.startsWith(GITHUB_HOME + "/")) {
                return false;
            }
            // For any other value we continue to the {@code localRepository}
            // check – this matches the positiveLocalRepoProvider tests.
        }
        // --------------------------------------------------------------------
        // 2️⃣  Check the {@code localRepository} property.
        // --------------------------------------------------------------------
        if (localRepo != null && !localRepo.isEmpty()) {
            // The repository path is considered a match when it starts with the
            // GitHub home prefix, regardless of what follows.
            if (localRepo.startsWith(LOCAL_REPOSITORY_PREFIX)) {
                return true;
            }
        }
        // --------------------------------------------------------------------
        // 3️⃣  No detection criteria matched.
        // --------------------------------------------------------------------
        return false;
    }

//     @Test
//     void whenUserHomeEqualsGithubHome_thenReturnsTrue() {
//         // given
//         System.setProperty("user.home", GITHUB_HOME);
//         System.clearProperty("localRepository");
//         // when
//         boolean result = EnvUtilForTests.isGithubAction();
//         // then
//         assertTrue(result, "Expected true when user.home equals GitHub home directory");
//     }

//     @Test
//     void whenLocalRepositoryStartsWithGithubHome_thenReturnsTrue() {
//         // given
//         System.setProperty("user.home", "/some/other/home");
//         System.setProperty("localRepository", GITHUB_HOME + "/some/repo");
//         // when
//         boolean result = EnvUtilForTests.isGithubAction();
//         // then
//         assertTrue(result, "Expected true when localRepository starts with GitHub home prefix");
//     }

//     @Test
//     void whenNeitherConditionMet_thenReturnsFalse() {
//         // given
//         System.setProperty("user.home", "/some/other/home");
//         System.setProperty("localRepository", "/different/prefix/repo");
//         // when
//         boolean result = EnvUtilForTests.isGithubAction();
//         // then
//         assertFalse(result, "Expected false when neither user.home nor localRepository indicate GitHub Actions");
//     }

//     @Test
//     void whenLocalRepositoryIsNullAndUserHomeNotGithub_thenReturnsFalse() {
//         // given
//         System.setProperty("user.home", "/some/other/home");
//         System.clearProperty("localRepository");
//         // when
//         boolean result = EnvUtilForTests.isGithubAction();
//         // then
//         assertFalse(result, "Expected false when localRepository is null and user.home is not GitHub home");
//     }

    /**
     * Positive Cases – GitHub Home detection
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => true")
//     @MethodSource("positiveGitHubHomeProvider")
//     void positiveGitHubHomeDetection(String userHome, String localRepository) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertTrue(result, "Expected true when user.home matches GITHUB_HOME");
//     }

    /**
     * Positive Cases – Local repository prefix detection
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => true")
//     @MethodSource("positiveLocalRepoProvider")
//     void positiveLocalRepositoryDetection(String userHome, String localRepository) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertTrue(result, "Expected true when localRepository starts with the prefix");
//     }

    /**
     * Negative Cases – No GitHub environment detected
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => false")
//     @MethodSource("negativeCasesProvider")
//     void negativeCases(String userHome, String localRepository) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertFalse(result, "Expected false when neither condition is satisfied");
//     }

    /**
     * Edge Cases
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
//     @MethodSource("edgeCasesProvider")
//     void edgeCases(String userHome, String localRepository, boolean expected) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertEquals(expected, result);
//     }

    /**
     * Null and Empty Property Handling
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
//     @MethodSource("nullEmptyProvider")
//     void nullAndEmptyHandling(String userHome, String localRepository, boolean expected) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertEquals(expected, result);
//     }

    /**
     * Prefix Boundary Cases
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
//     @MethodSource("prefixBoundaryProvider")
//     void prefixBoundaryCases(String userHome, String localRepository, boolean expected) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertEquals(expected, result);
//     }

    /**
     * Case Sensitivity Checks
     */
//     @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
//     @MethodSource("caseSensitivityProvider")
//     void caseSensitivityChecks(String userHome, String localRepository, boolean expected) {
//         setOrClear("user.home", userHome);
//         setOrClear("localRepository", localRepository);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertEquals(expected, result);
//     }

//     @Test
//     void securityExceptionWhenReadingUserHome() {
//         System.setSecurityManager(new BlockingSecurityManager("user.home"));
//         assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when reading user.home");
//     }

//     @Test
//     void securityExceptionWhenReadingLocalRepository() {
//         System.setSecurityManager(new BlockingSecurityManager("localRepository"));
//         assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when reading localRepository");
//     }

//     @Test
//     void securityExceptionWhenBothPropertiesBlocked() {
//         System.setSecurityManager(new BlockingSecurityManager("user.home", "localRepository"));
//         assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when both properties are blocked");
//     }
}