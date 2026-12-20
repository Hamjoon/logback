package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isMac_Test {

    /**
     * Holds the original value of the "os.name" system property so we can restore it after the tests.
     */
    private static String originalOsName;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original OS name to avoid side‑effects on other tests.
        originalOsName = System.getProperty("os.name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the property after each test to keep tests independent.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final cleanup – ensure the original value is restored even if a test failed.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    /**
     * Supplies all test cases for {@link #givenVariousOsNames_whenIsMac_thenBehavesAsExpected}.
     *
     * @return a stream of {@link Arguments} containing {@code os.name}, expected outcome, and description.
     */
    private static Stream<Arguments> isMacProvider() {
        return Stream.of(// Positive matches – substring "Mac" present (case‑sensitive)
        Arguments.of("Mac OS X", true, "Standard macOS identifier should be recognised."), Arguments.of("MacOS", true, "No space but contains \"Mac\" – should return true."), Arguments.of("SomeMacMachine", true, "\"Mac\" appears in the middle – should return true."), Arguments.of("Mackintosh", true, "Starts with \"Mac\" – should return true."), // Negative matches – no "Mac" substring
        Arguments.of("Windows 10", false, "Windows OS name does not contain \"Mac\" – should return false."), Arguments.of("Linux", false, "Linux OS name does not contain \"Mac\" – should return false."), // Case‑sensitivity check
        Arguments.of("macOS", false, "Lower‑case \"m\" – detection is case‑sensitive, expect false."), // Empty string
        Arguments.of("", false, "Empty os.name – indexOf returns -1, expect false."), // Null property – should throw NPE
        Arguments.of(null, NullPointerException.class, "Missing os.name property – calling indexOf on null should throw NPE."));
    }

    @Test
    void givenMacOsName_whenIsMac_thenReturnsTrue() {
        // given
        System.setProperty("os.name", "Mac OS X");
        // when
        boolean result = EnvUtilForTests.isMac();
        // then
        assertTrue(result, "isMac() should return true for an OS name containing 'Mac'");
    }

    @Test
    void givenNonMacOsName_whenIsMac_thenReturnsFalse() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtilForTests.isMac();
        // then
        assertFalse(result, "isMac() should return false for an OS name not containing 'Mac'");
    }

    @Test
    void givenOsNameWithoutMacSubstring_whenIsMac_thenReturnsFalse() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isMac();
        // then
        assertFalse(result, "isMac() should return false for Linux OS name");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test cases.
     *
     * <ul>
     *   <li>Various {@code os.name} values that contain the substring {@code "Mac"} – expecting {@code true}.</li>
     *   <li>Values without the substring – expecting {@code false}.</li>
     *   <li>Case‑sensitive check – {@code "macOS"} should yield {@code false}.</li>
     *   <li>Empty string – should yield {@code false}.</li>
     *   <li>Missing property (null) – should throw {@link NullPointerException}.</li>
     * </ul>
     *
     * @param osName      the value to set for {@code System.getProperty("os.name")} (null means the property is cleared)
     * @param expected    either a {@link Boolean} indicating the expected return value,
     *                    or a {@link Class} of the exception that should be thrown.
     * @param description textual description of the scenario (used as assertion message).
     */
    @ParameterizedTest(name = "{index}: os.name=''{0}'' → {1}")
    @MethodSource("isMacProvider")
    void givenVariousOsNames_whenIsMac_thenBehavesAsExpected(String osName, Object expected, String description) {
        // Arrange: set or clear the system property according to the test data
        if (osName == null) {
            System.clearProperty("os.name");
        } else {
            System.setProperty("os.name", osName);
        }
        // Act & Assert
        if (expected instanceof Boolean) {
            boolean actual = EnvUtilForTests.isMac();
            assertEquals(expected, actual, description);
        } else if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, EnvUtilForTests::isMac, description);
        } else {
            fail("Test data error: expected must be Boolean or Exception class");
        }
    }
}
