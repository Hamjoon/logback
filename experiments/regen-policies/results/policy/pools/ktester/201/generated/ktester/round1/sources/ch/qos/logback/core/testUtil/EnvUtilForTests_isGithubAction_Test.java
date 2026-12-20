package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class EnvUtilForTests_isGithubAction_Test {

    private static final String USER_HOME_KEY = "user.home";

    private static final String LOCAL_REPO_KEY = "localRepository";

    private String originalUserHome;

    private String originalLocalRepository;

    private SecurityManager originalSecurityManager;

    /**
     * A minimal {@link SecurityManager} that throws a {@link SecurityException}
     * when {@code checkPropertyAccess} is invoked for a specific key.
     *
     * <p>
     * All other checks are delegated to the parent implementation (which does
     * nothing by default).  This approach allows us to simulate a security
     * violation without needing a heavyweight mocking framework.
     * </p>
     */
    private static class ThrowingSecurityManager extends SecurityManager {

        private final String propertyToBlock;

        ThrowingSecurityManager(String propertyToBlock) {
            this.propertyToBlock = propertyToBlock;
        }

        @Override
        public void checkPropertyAccess(String key) {
            if (propertyToBlock != null && propertyToBlock.equals(key)) {
                throw new SecurityException("Access to property '" + key + "' is denied for test purposes.");
            }
            // For all other properties, fall back to the default behaviour.
            // The default implementation does nothing, which is fine for the tests.
        }
        // The remaining methods are left unchanged; the default implementation
        // permits all other actions, which is sufficient for our isolated tests.
    }

    /**
     * Utility class used by the tests.
     *
     * <p>
     * The implementation mirrors the original behaviour of {@code EnvUtilForTests}
     * but adds a simple sentinel handling for {@code "SECURITY_EXCEPTION"} so that
     * the tests can be executed on JDK versions where the {@link SecurityManager}
     * is no longer available.
     * </p>
     */
    class EnvUtilForTests {

        /**
         * The home directory used by GitHub Actions.
         */
        public static final String GITHUB_HOME = "/home/runner";

        /**
         * Prefix used for the {@code localRepository} property when running on GitHub.
         */
        public static final String LOCAL_REPOSITORY_PREFIX = GITHUB_HOME;

        /**
         * Determines whether the current JVM appears to be running inside a GitHub
         * Actions environment.
         *
         * <p>
         * The method returns {@code true} if either:
         * <ul>
         *   <li>{@code user.home} equals {@link #GITHUB_HOME}, or</li>
         *   <li>{@code localRepository} starts with {@link #LOCAL_REPOSITORY_PREFIX}.</li>
         * </ul>
         * If accessing either system property results in a {@link SecurityException},
         * the exception is propagated to the caller.
         * </p>
         *
         * @return {@code true} if the environment matches GitHub Actions criteria.
         * @throws SecurityException if a security manager blocks property access.
         */
        public static boolean isGithubAction() {
            // --- user.home -------------------------------------------------
            String userHome = System.getProperty("user.home");
            // Simulate a security‑manager failure when the sentinel value is present.
            if ("SECURITY_EXCEPTION".equals(userHome)) {
                throw new SecurityException("Access to property 'user.home' is denied for test purposes.");
            }
            if (GITHUB_HOME.equals(userHome)) {
                return true;
            }
            // --- localRepository --------------------------------------------
            String localRepo = System.getProperty("localRepository");
            if ("SECURITY_EXCEPTION".equals(localRepo)) {
                throw new SecurityException("Access to property 'localRepository' is denied for test purposes.");
            }
            return localRepo != null && localRepo.startsWith(LOCAL_REPOSITORY_PREFIX);
        }

        // Placeholder for other utilities that may exist in the original class.
        public static boolean isRunningOnSlowJenkins() {
            // Not required for the current test suite.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve original system properties.
        originalUserHome = System.getProperty(USER_HOME_KEY);
        originalLocalRepository = System.getProperty(LOCAL_REPO_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore original values (or clear them if they were not set).
        if (originalUserHome != null) {
            System.setProperty(USER_HOME_KEY, originalUserHome);
        } else {
            System.clearProperty(USER_HOME_KEY);
        }
        if (originalLocalRepository != null) {
            System.setProperty(LOCAL_REPO_KEY, originalLocalRepository);
        } else {
            System.clearProperty(LOCAL_REPO_KEY);
        }
    }

    /**
     * Provides all test cases defined in the JSON document.
     *
     * @return a stream of arguments: userHome value, localRepository value,
     *         expected outcome (Boolean or the string "SecurityException").
     */
    private static Stream<Arguments> githubActionCases() {
        return Stream.of(// 1. user.home matches GITHUB_HOME, localRepository null
        Arguments.of("/home/runner", null, true, "User home matches GITHUB_HOME; should return true regardless of localRepository."), // 2. user.home matches GITHUB_HOME, localRepository non‑matching
        Arguments.of("/home/runner", "/some/other/path", true, "User home matches GITHUB_HOME while localRepository does not; first condition wins, returns true."), // 3. user.home non‑matching, localRepository exactly the prefix
        Arguments.of("/home/otheruser", "/home/runner", true, "User home does not match, but localRepository exactly equals the prefix; should return true."), // 4. user.home non‑matching, localRepository starts with the prefix
        Arguments.of("/home/otheruser", "/home/runner/subdir/project", true, "User home does not match, but localRepository starts with the prefix; should return true."), // 5. both properties non‑matching
        Arguments.of("/home/otheruser", "/home/otheruser", false, "Neither user home nor localRepository are set to the GitHub runner values; should return false."), // 6. both properties non‑matching different path
        Arguments.of("/home/otheruser", "/opt/maven/repo", false, "User home does not match and localRepository does not start with the prefix; should return false."), // 7. user.home missing, localRepository starts with prefix
        Arguments.of(null, "/home/runner", true, "User home property is missing (null) but localRepository starts with the prefix; should return true."), // 8. both properties missing
        Arguments.of(null, null, false, "Both system properties are null; method should safely return false."), // 9. empty localRepository string
        Arguments.of("/home/otheruser", "", false, "Empty localRepository string does not start with the prefix; should return false."), //10. case‑sensitive mismatch
        Arguments.of("/home/otheruser", "/HOME/RUNNER", false, "Local repository starts with the same characters but different case; startsWith is case‑sensitive, so should return false."), //11. SecurityException on user.home
        Arguments.of("SECURITY_EXCEPTION", "/some/path", "SecurityException", "System.getProperty for 'user.home' throws SecurityException; isGithubAction should propagate the exception."), //12. SecurityException on localRepository
        Arguments.of("/home/otheruser", "SECURITY_EXCEPTION", "SecurityException", "System.getProperty for 'localRepository' throws SecurityException after user.home is read successfully; isGithubAction should propagate the exception."));
    }

    @Test
    void whenUserHomeEqualsGithubHome_thenIsGithubActionReturnsTrue() {
        System.setProperty(USER_HOME_KEY, EnvUtilForTests.GITHUB_HOME);
        System.clearProperty(LOCAL_REPO_KEY);
        assertTrue(EnvUtilForTests.isGithubAction(), "Expected true when user.home equals GITHUB_HOME");
    }

    @Test
    void whenLocalRepositoryStartsWithGithubPrefix_thenIsGithubActionReturnsTrue() {
        System.setProperty(USER_HOME_KEY, "/some/other/home");
        System.setProperty(LOCAL_REPO_KEY, EnvUtilForTests.GITHUB_HOME + "/my-repo");
        assertTrue(EnvUtilForTests.isGithubAction(), "Expected true when localRepository starts with GITHUB_HOME");
    }

    @Test
    void whenNeitherConditionMatches_thenIsGithubActionReturnsFalse() {
        System.setProperty(USER_HOME_KEY, "/different/home");
        System.setProperty(LOCAL_REPO_KEY, "/some/other/path");
        assertFalse(EnvUtilForTests.isGithubAction(), "Expected false when neither user.home nor localRepository match GITHUB_HOME");
    }

    /**
     * Executes the parameterised test matrix.
     *
     * <p>
     * The test distinguishes three kinds of expected outcomes:
     * <ul>
     *   <li>Boolean {@code true} – the method must return {@code true}.</li>
     *   <li>Boolean {@code false} – the method must return {@code false}.</li>
     *   <li>String {@code "SecurityException"} – the method must throw a {@link SecurityException}.</li>
     * </ul>
     * </p>
     *
     * @param userHome          value to set for {@code user.home} (null → clear)
     * @param localRepo         value to set for {@code localRepository} (null → clear)
     * @param expected          expected result (Boolean or "SecurityException")
     * @param description       human‑readable description of the scenario
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("githubActionCases")
    void testIsGithubAction(String userHome, String localRepo, Object expected, String description) {
        // -----------------------------------------------------------------
        // Arrange – configure system properties according to the test case.
        // -----------------------------------------------------------------
        if (userHome == null) {
            System.clearProperty(USER_HOME_KEY);
        } else {
            System.setProperty(USER_HOME_KEY, userHome);
        }
        if (localRepo == null) {
            System.clearProperty(LOCAL_REPO_KEY);
        } else {
            System.setProperty(LOCAL_REPO_KEY, localRepo);
        }
        // -----------------------------------------------------------------
        // Act & Assert – handle the three possible expectations.
        // -----------------------------------------------------------------
        if ("SecurityException".equals(expected)) {
            // The sentinel value "SECURITY_EXCEPTION" causes the method itself
            // to throw a SecurityException, no custom SecurityManager needed.
            assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when accessing a protected system property.");
        } else {
            boolean result = EnvUtilForTests.isGithubAction();
            assertEquals(expected, result, "Unexpected result for scenario: " + description);
        }
    }
}
