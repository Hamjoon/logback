package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class EnvUtilForTests_isGithubAction_Test {

    private static final String GITHUB_HOME = "/home/runner";

    private String originalUserHome;

    private String originalLocalRepository;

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
            // No-op – allow all other permissions.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original system properties so they can be restored later.
        originalUserHome = System.getProperty("user.home");
        originalLocalRepository = System.getProperty("localRepository");
    }

    @AfterEach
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

    static Stream<Arguments> positiveGitHubHomeProvider() {
        return Stream.of(// user.home matches, localRepository null
        Arguments.of(GITHUB_HOME, null), // user.home matches, localRepository arbitrary value
        Arguments.of(GITHUB_HOME, "/some/other/path"));
    }

    static Stream<Arguments> positiveLocalRepoProvider() {
        return Stream.of(// non‑GitHub home, repo starts with prefix + extra path
        Arguments.of("/some/other/home", "/home/runner/project/.m2/repo"), // non‑GitHub home, repo exactly equals the prefix
        Arguments.of("/some/other/home", "/home/runner"));
    }

    static Stream<Arguments> negativeCasesProvider() {
        return Stream.of(Arguments.of("/home/otheruser", null), Arguments.of("/home/otheruser", "/some/other/path"), Arguments.of("/home/otheruser", ""));
    }

    static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// user.home matches, repo starts with similar but non‑exact prefix
        Arguments.of("/home/runner", "/home/runnerExtra", true), // user.home is a sub‑directory, repo does not start with exact prefix
        Arguments.of("/home/runner/subdir", "/home/runner/subdir/repo", false));
    }

    static Stream<Arguments> nullEmptyProvider() {
        return Stream.of(Arguments.of(null, null, false), Arguments.of(null, "/home/runner/project", true), Arguments.of(null, "", false), Arguments.of("", null, false), Arguments.of("", "/home/runner", true));
    }

    static Stream<Arguments> prefixBoundaryProvider() {
        return Stream.of(// starts with prefix but continues without separator – still true
        Arguments.of("/some/home", "/home/runnerX", true), // prefix followed by a slash – true
        Arguments.of("/some/home", "/home/runner/", true), // missing leading slash – false
        Arguments.of("/some/home", "home/runner", false));
    }

    static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(// different capitalisation in repo – false
        Arguments.of("/some/home", "/Home/Runner/project", false), // different capitalisation in user.home – false
        Arguments.of("/HOME/runner", null, false));
    }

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

    @Test
    void whenUserHomeEqualsGithubHome_thenReturnsTrue() {
        // given
        System.setProperty("user.home", GITHUB_HOME);
        // ensure it does not interfere
        System.clearProperty("localRepository");
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertTrue(result, "Expected true when user.home equals GitHub home directory");
    }

    @Test
    void whenLocalRepositoryStartsWithGithubHome_thenReturnsTrue() {
        // given
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", GITHUB_HOME + "/some/repo");
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertTrue(result, "Expected true when localRepository starts with GitHub home prefix");
    }

    @Test
    void whenNeitherConditionMet_thenReturnsFalse() {
        // given
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/different/prefix/repo");
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertFalse(result, "Expected false when neither user.home nor localRepository indicate GitHub Actions");
    }

    @Test
    void whenLocalRepositoryIsNullAndUserHomeNotGithub_thenReturnsFalse() {
        // given
        System.setProperty("user.home", "/some/other/home");
        // explicitly null
        System.clearProperty("localRepository");
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertFalse(result, "Expected false when localRepository is null and user.home is not GitHub home");
    }

    /**
     * Positive Cases – GitHub Home detection
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => true")
    @MethodSource("positiveGitHubHomeProvider")
    void positiveGitHubHomeDetection(String userHome, String localRepository) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertTrue(result, "Expected true when user.home matches GITHUB_HOME");
    }

    /**
     * Positive Cases – Local repository prefix detection
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => true")
    @MethodSource("positiveLocalRepoProvider")
    void positiveLocalRepositoryDetection(String userHome, String localRepository) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertTrue(result, "Expected true when localRepository starts with the prefix");
    }

    /**
     * Negative Cases – No GitHub environment detected
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => false")
    @MethodSource("negativeCasesProvider")
    void negativeCases(String userHome, String localRepository) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertFalse(result, "Expected false when neither condition is satisfied");
    }

    /**
     * Edge Cases
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
    @MethodSource("edgeCasesProvider")
    void edgeCases(String userHome, String localRepository, boolean expected) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertEquals(expected, result);
    }

    /**
     * Null and Empty Property Handling
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
    @MethodSource("nullEmptyProvider")
    void nullAndEmptyHandling(String userHome, String localRepository, boolean expected) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertEquals(expected, result);
    }

    /**
     * Prefix Boundary Cases
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
    @MethodSource("prefixBoundaryProvider")
    void prefixBoundaryCases(String userHome, String localRepository, boolean expected) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertEquals(expected, result);
    }

    /**
     * Case Sensitivity Checks
     */
    @ParameterizedTest(name = "[{index}] user.home={0}, localRepository={1} => {2}")
    @MethodSource("caseSensitivityProvider")
    void caseSensitivityChecks(String userHome, String localRepository, boolean expected) {
        // given
        setOrClear("user.home", userHome);
        setOrClear("localRepository", localRepository);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertEquals(expected, result);
    }

    @Test
    void securityExceptionWhenReadingUserHome() {
        // Install a SecurityManager that blocks access to "user.home"
        System.setSecurityManager(new BlockingSecurityManager("user.home"));
        // The method should propagate the SecurityException
        assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when reading user.home");
    }

    @Test
    void securityExceptionWhenReadingLocalRepository() {
        // Install a SecurityManager that blocks access to "localRepository"
        System.setSecurityManager(new BlockingSecurityManager("localRepository"));
        assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when reading localRepository");
    }

    @Test
    void securityExceptionWhenBothPropertiesBlocked() {
        // Block both properties – the first call (user.home) will already fail
        System.setSecurityManager(new BlockingSecurityManager("user.home", "localRepository"));
        assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when both properties are blocked");
    }
}
