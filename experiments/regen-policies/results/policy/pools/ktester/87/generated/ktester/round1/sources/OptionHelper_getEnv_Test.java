package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Permission;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getEnv_Test {

    /**
     * Holds the original security manager so we can restore it after the tests.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Name of a temporary environment variable whose value is the empty string.
     */
    private static final String EMPTY_VAR_NAME = "OPTIONHELPER_EMPTY_TEST_VAR";

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the current security manager (may be null)
        originalSecurityManager = System.getSecurityManager();
        // Ensure the temporary empty variable is present for the related test case.
        // If it already exists we keep the original value to restore later.
        injectEnvVariable(EMPTY_VAR_NAME, "");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with the original security manager
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any security manager that a test may have installed
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore original security manager for the JVM
        System.setSecurityManager(originalSecurityManager);
        // Remove the temporary empty variable (if it existed before the test suite we restore it)
        removeEnvVariable(EMPTY_VAR_NAME);
    }

    /**
     * Supplies test data for {@link #testGetEnvEdgeCases}.
     *
     * <ul>
     *   <li>empty string key → null (System.getenv returns null)</li>
     *   <li>empty variable value → "" (we injected this variable in {@link #setupBeforeAll})</li>
     *   <li>very long non‑existent key → null</li>
     *   <li>null key → NullPointerException (System.getenv throws NPE)</li>
     * </ul>
     */
    private static Stream<Arguments> provideEdgeCases() {
        // Long key (>256 chars) – unlikely to exist
        String longKey = "A".repeat(300);
        return Stream.of(// empty string as key
        Arguments.of("", null, null), // variable that exists with empty string value
        Arguments.of(EMPTY_VAR_NAME, "", null), // very long key that does not exist
        Arguments.of(longKey, null, null), // null key – System.getenv throws NPE
        Arguments.of(null, null, NullPointerException.class));
    }

    /**
     * Removes the temporary environment variable added in {@link #setupBeforeAll}.
     *
     * @param key variable name to remove
     */
    private static void removeEnvVariable(String key) {
        injectEnvVariable(key, null);
    }

    /**
     * Verify that a known environment variable is returned.
     * Most operating systems define {@code PATH}; if it is not defined we simply skip the test.
     */
    @Test
    void testGetEnvExistingVariable() {
        String key = "PATH";
        String value = OptionHelper.getEnv(key);
        // If the variable is not defined on the platform, the test is not meaningful.
        // In that case we skip the assertion rather than failing.
        if (value == null) {
            assumeTrue(false, "PATH environment variable not defined on this platform");
        } else {
            assertEquals(System.getenv(key), value, "OptionHelper.getEnv should return the same value as System.getenv");
        }
    }

    /**
     * Verify that {@code null} is returned when the variable is not present.
     */
    @Test
    void testGetEnvUndefinedVariable() {
        // Choose a key that is extremely unlikely to exist.
        String key = "THIS_ENV_VAR_SHOULD_NEVER_EXIST_1234567890";
        assertNull(OptionHelper.getEnv(key), "OptionHelper.getEnv should return null for undefined environment variables");
    }

    /**
     * Verify that a {@link SecurityException} thrown by the security manager is handled
     * gracefully and results in a {@code null} return value.
     */
    @Test
    void testGetEnvSecurityExceptionHandled() {
        // Install a security manager that throws SecurityException for getenv calls.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Intercept RuntimePermission checks for environment variable access.
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                    throw new SecurityException("Access to environment variables is prohibited by test security manager");
                }
                // Allow everything else.
            }
        });
        // The key does not matter – the security manager will throw before the lookup occurs.
        String result = OptionHelper.getEnv("ANY_KEY");
        assertNull(result, "When a SecurityException is thrown, getEnv should return null");
    }

    /**
     * Parameterized test that covers the remaining edge‑case scenarios described in the
     * JSON test definition.
     */
    @ParameterizedTest(name = "{index}: key=''{0}'' → expected={2}")
    @MethodSource("provideEdgeCases")
    void testGetEnvEdgeCases(String key, String expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception (e.g., NullPointerException for a null key)
            assertThrows(expectedException, () -> OptionHelper.getEnv(key));
        } else {
            // Normal return value – may be null, empty string or a concrete value
            String actual = OptionHelper.getEnv(key);
            assertEquals(expectedValue, actual, () -> "Unexpected value for key='" + key + "'");
        }
    }

    /**
     * Inserts or overwrites an environment variable for the current JVM process.
     *
     * @param key   variable name
     * @param value variable value (may be {@code null} to remove)
     */
    @SuppressWarnings("unchecked")
    private static void injectEnvVariable(String key, String value) {
        try {
            // The map returned by System.getenv() is an unmodifiable wrapper.
            // Its underlying mutable map is stored in a private field named "m".
            Map<String, String> env = System.getenv();
            Class<?> envClass = env.getClass();
            // The wrapper class name differs between JDK versions but always contains
            // "UnmodifiableMap".  We handle the known implementation.
            if (!envClass.getName().contains("UnmodifiableMap")) {
                // Fallback for unexpected implementations – try the old ProcessEnvironment approach.
                injectViaProcessEnvironment(key, value);
                return;
            }
            Field mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Map<String, String> modifiableEnv = (Map<String, String>) mField.get(env);
            if (value == null) {
                modifiableEnv.remove(key);
            } else {
                modifiableEnv.put(key, value);
            }
            // On Windows there is a second case‑insensitive map that mirrors the
            // same data.  The unmodifiable wrapper also contains it, but modifying
            // the underlying map is sufficient for both platforms.
        } catch (Exception e) {
            // If the above fails (e.g., because the JDK changed its internals), fall back
            // to the legacy reflection on ProcessEnvironment, which may still work on older JDKs.
            try {
                injectViaProcessEnvironment(key, value);
            } catch (Exception ex) {
                throw new IllegalStateException("Unable to inject environment variable for testing", ex);
            }
        }
    }

    /**
     * Legacy injection method that accesses {@code java.lang.ProcessEnvironment}
     * fields directly.  Used only as a fallback for older JDKs where the module
     * system does not block reflective access.
     */
    @SuppressWarnings("unchecked")
    private static void injectViaProcessEnvironment(String key, String value) throws Exception {
        Class<?> peClass = Class.forName("java.lang.ProcessEnvironment");
        // theEnvironment (present on all platforms)
        Field theEnvField = peClass.getDeclaredField("theEnvironment");
        theEnvField.setAccessible(true);
        Map<String, String> theEnv = (Map<String, String>) theEnvField.get(null);
        if (value == null) {
            theEnv.remove(key);
        } else {
            theEnv.put(key, value);
        }
        // theCaseInsensitiveEnvironment (Windows only)
        try {
            Field ciEnvField = peClass.getDeclaredField("theCaseInsensitiveEnvironment");
            ciEnvField.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) ciEnvField.get(null);
            if (value == null) {
                ciEnv.remove(key);
            } else {
                ciEnv.put(key, value);
            }
        } catch (NoSuchFieldException ignored) {
            // Not present on non‑Windows platforms – ignore.
        }
    }
}
