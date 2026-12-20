package ch.qos.logback.core.testUtil;

class EnvUtilForTests_isGithubAction_Test {

    private static final String USER_HOME_KEY = "user.home";

    private static final String LOCAL_REPO_KEY = "localRepository";

    private String originalUserHome;

    private String originalLocalRepo;

    /**
     * The home directory used by GitHub Actions runners.
     */
    public static final String GITHUB_HOME = "/home/runner";

    /**
     * Prefix that GitHub Actions sets for the {@code localRepository} property.
     */
    public static final String LOCAL_REPOSITORY_PREFIX = "/home/runner";

    /**
     * Helper {@link SecurityManager} that throws {@link SecurityException}
     * when a specific property key is accessed.
     */
    private static class ThrowingSecurityManager extends SecurityManager {

        private final String deniedKey;

        ThrowingSecurityManager(String deniedKey) {
            this.deniedKey = deniedKey;
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // allow everything else
        }

        @Override
        public void checkPropertyAccess(String key) {
            if (deniedKey.equals(key)) {
                throw new SecurityException("Access denied to property: " + key);
            }
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original system properties so we can restore them later.
        originalUserHome = System.getProperty(USER_HOME_KEY);
        originalLocalRepo = System.getProperty(LOCAL_REPO_KEY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original values (or clear them if they were not set).
        if (originalUserHome != null) {
            System.setProperty(USER_HOME_KEY, originalUserHome);
        } else {
            System.clearProperty(USER_HOME_KEY);
        }
        if (originalLocalRepo != null) {
            System.setProperty(LOCAL_REPO_KEY, originalLocalRepo);
        } else {
            System.clearProperty(LOCAL_REPO_KEY);
        }
        // Ensure any custom SecurityManager installed by a test is removed.
        // On JDKs where setting a SecurityManager is unsupported this call would
        // throw UnsupportedOperationException, so we guard against it.
        if (System.getSecurityManager() != null) {
            try {
                System.setSecurityManager(null);
            } catch (UnsupportedOperationException ignored) {
                // No‑op – the platform does not allow a SecurityManager.
            }
        }
    }

    /**
     * Provides a stream of arguments representing the different scenarios
     * described in the JSON test cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>userHome value (null → property cleared, empty string allowed)</li>
     *   <li>localRepository value (null → property cleared, empty string allowed)</li>
     *   <li>expected boolean result</li>
     *   <li>human‑readable description for the test report</li>
     * </ul>
     */
//     private static Stream<Arguments> githubActionScenarios() {
//         return // 1. user.home equals GITHUB_HOME, localRepository not set → true
//         Stream.// 1. user.home equals GITHUB_HOME, localRepository not set → true
//         of(// 2. user.home different, localRepository starts with GITHUB_HOME → true
//         Arguments.of(EnvUtilForTests.GITHUB_HOME, null, true, "user.home equals GITHUB_HOME (/home/runner) and localRepository is not set; first condition triggers."), // 3. both conditions satisfied → true
//         Arguments.of("/some/other/home", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/project", true, "user.home is different, but localRepository starts with GITHUB_HOME (/home/runner/project); second condition triggers."), // 4. neither condition satisfied, localRepository set → false
//         Arguments.of(EnvUtilForTests.GITHUB_HOME, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/project", true, "Both conditions satisfied: user.home equals GITHUB_HOME and localRepository also starts with the same prefix."), // 5. neither condition satisfied, localRepository unset → false
//         Arguments.of("/home/regularuser", "/some/other/repo", false, "Neither condition satisfied: user.home is a normal home directory and localRepository is set to a non‑matching path."), // 6. user.home equals GITHUB_HOME, localRepository non‑matching → true (first wins)
//         Arguments.of("/home/regularuser", null, false, "Neither condition satisfied: user.home is a normal home directory and localRepository is unset."), // 7. both properties null → false
//         Arguments.of(EnvUtilForTests.GITHUB_HOME, "/some/other/path", true, "user.home equals GITHUB_HOME while localRepository is set to a non‑matching path; first condition alone returns true."), // 8. user.home null, localRepository starts with GITHUB_HOME → true
//         Arguments.of(null, null, false, "Both system properties are null (user.home and localRepository); method should safely return false."), // 9. user.home null, localRepository empty string → false
//         Arguments.of(null, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/any", true, "user.home is null, but localRepository starts with GITHUB_HOME; second condition returns true."), // 10. localRepository exactly the prefix → true
//         Arguments.of(null, "", false, "user.home is null and localRepository is an empty string; no condition matches."), // 11. localRepository prefix with extra segments → true
//         Arguments.of("/some/other/home", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX, true, "localRepository is exactly the prefix '/home/runner'; startsWith check returns true."), // 12. case‑different prefix → false (startsWith is case‑sensitive)
//         Arguments.of("/some/other/home", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/sub/dir", true, "localRepository is '/home/runner' followed by additional path segments; startsWith check returns true."), Arguments.of("/some/other/home", "/Home/Runner/project", false, "localRepository starts with a case‑different prefix '/Home/Runner'; startsWith is case‑sensitive, so returns false."));
//     }

    /**
     * Helper that checks whether the current JVM permits installing a
     * {@link SecurityManager}.  On recent JDKs this operation throws
     * {@link UnsupportedOperationException}.  When not supported we skip the
     * test via {@link Assumptions#assumeTrue(boolean, String)}.
     */
    private static boolean canInstallSecurityManager() {
        try {
            System.setSecurityManager(new SecurityManager());
            System.setSecurityManager(null);
            return true;
        } catch (UnsupportedOperationException | SecurityException e) {
            // Either the operation is not supported or the environment forbids it.
            return false;
        }
    }

    /**
     * Determines whether the current JVM appears to be running inside a GitHub
     * Actions environment.
     *
     * @return {@code true} if either {@code user.home} equals {@link #GITHUB_HOME}
     *         or {@code localRepository} starts with {@link #LOCAL_REPOSITORY_PREFIX};
     *         {@code false} otherwise.
     * @throws SecurityException if a {@link SecurityManager} prevents reading the
     *         relevant system properties.
     */
    public static boolean isGithubAction() {
        // First condition – check user.home.
        try {
            String userHome = System.getProperty("user.home");
            if (GITHUB_HOME.equals(userHome)) {
                // first condition satisfied
                return true;
            }
        } catch (SecurityException se) {
            // Propagate – the test expects the exception to surface.
            throw se;
        }
        // Second condition – check localRepository.
        try {
            String localRepo = System.getProperty("localRepository");
            // null or empty string must not match; startsWith on an empty string would
            // incorrectly return true, so we guard against that.
            if (localRepo != null && !localRepo.isEmpty() && localRepo.startsWith(LOCAL_REPOSITORY_PREFIX)) {
                // second condition satisfied
                return true;
            }
        } catch (SecurityException se) {
            // Propagate – the test expects the exception to surface.
            throw se;
        }
        // Neither condition matched.
        return false;
    }

    /**
     * Placeholder for another utility method present in the original project.
     * It is not used by the current test suite but is kept to preserve API
     * compatibility.
     *
     * @return {@code false} – the implementation is irrelevant for the tests.
     */
    public static boolean isRunningOnSlowJenkins() {
        return false;
    }

//     @Test
//     void givenUserHomeEqualsGithubHome_whenIsGithubAction_thenReturnsTrue() {
//         System.setProperty(USER_HOME_KEY, EnvUtilForTests.GITHUB_HOME);
//         System.clearProperty(LOCAL_REPO_KEY);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertTrue(result, "Expected true when user.home equals GITHUB_HOME");
//     }

//     @Test
//     void givenLocalRepositoryStartsWithGithubPrefix_whenIsGithubAction_thenReturnsTrue() {
//         System.setProperty(USER_HOME_KEY, "/some/other/home");
//         System.setProperty(LOCAL_REPO_KEY, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myproject");
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertTrue(result, "Expected true when localRepository starts with LOCAL_REPOSITORY_PREFIX");
//     }

//     @Test
//     void givenNoGithubIndicators_whenIsGithubAction_thenReturnsFalse() {
//         System.setProperty(USER_HOME_KEY, "/home/regularuser");
//         System.setProperty(LOCAL_REPO_KEY, "/some/other/repo");
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertFalse(result, "Expected false when neither user.home nor localRepository indicate GitHub Actions");
//     }

//     @Test
//     void givenNullLocalRepositoryAndNonGithubHome_whenIsGithubAction_thenReturnsFalse() {
//         System.setProperty(USER_HOME_KEY, "/home/regularuser");
//         System.clearProperty(LOCAL_REPO_KEY);
//         boolean result = EnvUtilForTests.isGithubAction();
//         assertFalse(result, "Expected false when localRepository is null and user.home is not GITHUB_HOME");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("githubActionScenarios")
//     void testIsGithubAction(String userHome, String localRepo, boolean expected, String description) {
//         if (userHome != null) {
//             System.setProperty(USER_HOME_KEY, userHome);
//         } else {
//             System.clearProperty(USER_HOME_KEY);
//         }
//         if (localRepo != null) {
//             System.setProperty(LOCAL_REPO_KEY, localRepo);
//         } else {
//             System.clearProperty(LOCAL_REPO_KEY);
//         }
//         boolean actual = EnvUtilForTests.isGithubAction();
//         assertEquals(expected, actual, () -> "Scenario failed: " + description);
//     }

//     @Test
//     void givenSecurityExceptionOnUserHomeAccess_whenIsGithubAction_thenThrowsSecurityException() {
//         Assumptions.assumeTrue(canInstallSecurityManager(), "SecurityManager not supported – skipping security‑exception test.");
//         System.setSecurityManager(new ThrowingSecurityManager(USER_HOME_KEY));
//         SecurityException ex = assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when accessing denied 'user.home' property");
//         assertTrue(ex.getMessage().contains(USER_HOME_KEY));
//     }

//     @Test
//     void givenSecurityExceptionOnLocalRepositoryAccess_whenIsGithubAction_thenThrowsSecurityException() {
//         Assumptions.assumeTrue(canInstallSecurityManager(), "SecurityManager not supported – skipping security‑exception test.");
//         // ensure first check passes
//         System.setProperty(USER_HOME_KEY, "/some/normal/home");
//         System.setSecurityManager(new ThrowingSecurityManager(LOCAL_REPO_KEY));
//         SecurityException ex = assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when accessing denied 'localRepository' property");
//         assertTrue(ex.getMessage().contains(LOCAL_REPO_KEY));
//     }
}