package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class OptionHelper_getSystemProperty_2_Test {

    private static final String TEST_KEY = "OptionHelperTestKey";

    private static final String TEST_VALUE = "OptionHelperTestValue";

    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current SecurityManager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
        // Ensure the test key is not present before each test.
        System.clearProperty(TEST_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the test property.
        System.clearProperty(TEST_KEY);
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Supplies test data for {@link #shouldBehaveAccordingToSystemProperty(String, String)}.
     *
     * <p>Two cases are provided:
     * <ul>
     *   <li>Existing property – we use {@code java.version} which is guaranteed
     *       to be defined on any JVM.</li>
     *   <li>Missing property – a deliberately unknown key.</li>
     * </ul>
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> normalBehaviorProvider() {
        // Existing property – we fetch the real value once and reuse it.
        String javaVersion = System.getProperty("java.version");
        return Stream.of(// Existing system property (should return the same value)
        org.junit.jupiter.params.provider.Arguments.of("java.version", javaVersion), // Non‑existent property (should return null)
        org.junit.jupiter.params.provider.Arguments.of("non.existent.property", null));
    }

    /**
     * Verify that the method returns the value of an existing system property.
     */
    @Test
    void shouldReturnValueWhenPropertyExists() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        String result = OptionHelper.getSystemProperty(TEST_KEY);
        assertEquals(TEST_VALUE, result, "Expected the system property value to be returned");
    }

    /**
     * Verify that the method returns {@code null} when the requested property is not defined.
     */
    @Test
    void shouldReturnNullWhenPropertyDoesNotExist() {
        // No property is set for TEST_KEY
        String result = OptionHelper.getSystemProperty(TEST_KEY);
        assertNull(result, "Expected null for a non‑existent system property");
    }

    /**
     * Verify that a {@link SecurityException} thrown by {@link System#getProperty(String)}
     * is caught and results in {@code null} being returned.
     *
     * This is achieved by installing a custom {@link SecurityManager} that denies
     * property access.
     */
    @Test
    void shouldReturnNullWhenSecurityExceptionIsThrown() {
        // Try to install a SecurityManager that denies property access.
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything else.
                }

                @Override
                public void checkPropertyAccess(String key) {
                    throw new SecurityException("Access denied for key: " + key);
                }
            });
        } catch (UnsupportedOperationException e) {
            // SecurityManager not supported on this JVM – skip the test.
            return;
        }
        // Even if we set the property, the custom SecurityManager will block access.
        System.setProperty(TEST_KEY, TEST_VALUE);
        String result = OptionHelper.getSystemProperty(TEST_KEY);
        assertNull(result, "Expected null when a SecurityException is thrown");
    }

    /**
     * Verifies that {@link OptionHelper#getSystemProperty(String)} returns the same
     * value as {@link System#getProperty(String)} for an existing key and
     * {@code null} for a missing key.
     *
     * @param key          the property key to query
     * @param expected     the expected result (null or the actual value)
     */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("normalBehaviorProvider")
    void shouldBehaveAccordingToSystemProperty(String key, String expected) {
        // Arrange: set the property only when an expected non‑null value is supplied.
        if (expected != null) {
            System.setProperty(key, expected);
        }
        // Act
        String actual = OptionHelper.getSystemProperty(key);
        // Assert
        assertEquals(expected, actual, () -> "Unexpected result for key '" + key + "'");
    }
}
