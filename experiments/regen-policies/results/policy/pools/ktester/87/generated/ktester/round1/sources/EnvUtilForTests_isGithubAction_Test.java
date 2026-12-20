package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class EnvUtilForTests_isGithubAction_Test {

    private static final String USER_HOME_KEY = "user.home";

    private static final String LOCAL_REPO_KEY = "localRepository";

    private String originalUserHome;

    private String originalLocalRepo;

    /**
     * Helper SecurityManager that throws {@link SecurityException} when a
     * specific property key is accessed.
     */
    private static class ThrowingSecurityManager extends SecurityManager {

        private final String deniedKey;

        ThrowingSecurityManager(String deniedKey) {
            this.deniedKey = deniedKey;
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // Allow everything else.
        }

        @Override
        public void checkPropertyAccess(String key) {
            if (deniedKey.equals(key)) {
                throw new SecurityException("Access denied to property: " + key);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original system properties so we can restore them later.
        originalUserHome = System.getProperty(USER_HOME_KEY);
        originalLocalRepo = System.getProperty(LOCAL_REPO_KEY);
    }

    @AfterEach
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
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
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
    private static Stream<Arguments> githubActionScenarios() {
        return Stream.of(// 1. user.home equals GITHUB_HOME, localRepository not set → true
        Arguments.of(EnvUtilForTests.GITHUB_HOME, null, true, "user.home equals GITHUB_HOME (/home/runner) and localRepository is not set; first condition triggers."), // 2. user.home different, localRepository starts with GITHUB_HOME → true
        Arguments.of("/some/other/home", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/project", true, "user.home is different, but localRepository starts with GITHUB_HOME (/home/runner/project); second condition triggers."), // 3. both conditions satisfied → true
        Arguments.of(EnvUtilForTests.GITHUB_HOME, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/project", true, "Both conditions satisfied: user.home equals GITHUB_HOME and localRepository also starts with the same prefix."), // 4. neither condition satisfied, localRepository set → false
        Arguments.of("/home/regularuser", "/some/other/repo", false, "Neither condition satisfied: user.home is a normal home directory and localRepository is set to a non‑matching path."), // 5. neither condition satisfied, localRepository unset → false
        Arguments.of("/home/regularuser", null, false, "Neither condition satisfied: user.home is a normal home directory and localRepository is unset."), // 6. user.home equals GITHUB_HOME, localRepository non‑matching → true (first wins)
        Arguments.of(EnvUtilForTests.GITHUB_HOME, "/some/other/path", true, "user.home equals GITHUB_HOME while localRepository is set to a non‑matching path; first condition alone returns true."), // 7. both properties null → false
        Arguments.of(null, null, false, "Both system properties are null (user.home and localRepository); method should safely return false."), // 8. user.home null, localRepository starts with GITHUB_HOME → true
        Arguments.of(null, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/any", true, "user.home is null, but localRepository starts with GITHUB_HOME; second condition returns true."), // 9. user.home null, localRepository empty string → false
        Arguments.of(null, "", false, "user.home is null and localRepository is an empty string; no condition matches."), // 10. localRepository exactly the prefix → true
        Arguments.of("/some/other/home", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX, true, "localRepository is exactly the prefix '/home/runner'; startsWith check returns true."), // 11. localRepository prefix with extra segments → true
        Arguments.of("/some/other/home", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/sub/dir", true, "localRepository is '/home/runner' followed by additional path segments; startsWith check returns true."), // 12. case‑different prefix → false (startsWith is case‑sensitive)
        Arguments.of("/some/other/home", "/Home/Runner/project", false, "localRepository starts with a case‑different prefix '/Home/Runner'; startsWith is case‑sensitive, so returns false."));
    }

    @Test
    void givenUserHomeEqualsGithubHome_whenIsGithubAction_thenReturnsTrue() {
        // given
        System.setProperty(USER_HOME_KEY, EnvUtilForTests.GITHUB_HOME);
        // ensure it does not interfere
        System.clearProperty(LOCAL_REPO_KEY);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertTrue(result, "Expected true when user.home equals GITHUB_HOME");
    }

    @Test
    void givenLocalRepositoryStartsWithGithubPrefix_whenIsGithubAction_thenReturnsTrue() {
        // given
        System.setProperty(USER_HOME_KEY, "/some/other/home");
        System.setProperty(LOCAL_REPO_KEY, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myproject");
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertTrue(result, "Expected true when localRepository starts with LOCAL_REPOSITORY_PREFIX");
    }

    @Test
    void givenNoGithubIndicators_whenIsGithubAction_thenReturnsFalse() {
        // given
        System.setProperty(USER_HOME_KEY, "/home/regularuser");
        System.setProperty(LOCAL_REPO_KEY, "/some/other/repo");
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertFalse(result, "Expected false when neither user.home nor localRepository indicate GitHub Actions");
    }

    @Test
    void givenNullLocalRepositoryAndNonGithubHome_whenIsGithubAction_thenReturnsFalse() {
        // given
        System.setProperty(USER_HOME_KEY, "/home/regularuser");
        // simulate null localRepository
        System.clearProperty(LOCAL_REPO_KEY);
        // when
        boolean result = EnvUtilForTests.isGithubAction();
        // then
        assertFalse(result, "Expected false when localRepository is null and user.home is not GITHUB_HOME");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("githubActionScenarios")
    void testIsGithubAction(String userHome, String localRepo, boolean expected, String description) {
        // -----------------------------------------------------------------
        // Arrange: set/clear system properties according to the scenario.
        // -----------------------------------------------------------------
        if (userHome != null) {
            System.setProperty(USER_HOME_KEY, userHome);
        } else {
            System.clearProperty(USER_HOME_KEY);
        }
        if (localRepo != null) {
            System.setProperty(LOCAL_REPO_KEY, localRepo);
        } else {
            System.clearProperty(LOCAL_REPO_KEY);
        }
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        boolean actual = EnvUtilForTests.isGithubAction();
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expected, actual, () -> "Scenario failed: " + description);
    }

    @Test
    void givenSecurityExceptionOnUserHomeAccess_whenIsGithubAction_thenThrowsSecurityException() {
        // Arrange: install a SecurityManager that denies access to "user.home"
        System.setSecurityManager(new ThrowingSecurityManager(USER_HOME_KEY));
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when accessing denied 'user.home' property");
        assertTrue(ex.getMessage().contains(USER_HOME_KEY));
    }

    @Test
    void givenSecurityExceptionOnLocalRepositoryAccess_whenIsGithubAction_thenThrowsSecurityException() {
        // Arrange: allow user.home but deny localRepository
        // ensure first check passes
        System.setProperty(USER_HOME_KEY, "/some/normal/home");
        System.setSecurityManager(new ThrowingSecurityManager(LOCAL_REPO_KEY));
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, EnvUtilForTests::isGithubAction, "Expected SecurityException when accessing denied 'localRepository' property");
        assertTrue(ex.getMessage().contains(LOCAL_REPO_KEY));
    }
}
