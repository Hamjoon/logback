package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isMacOs_Test {

    /**
     * Holds the original value of the "os.name" system property so we can restore it after each test.
     */
    private String originalOsName;

    @BeforeEach
    void setupBeforeEach() {
        // Save the current value before we start mutating it.
        originalOsName = System.getProperty("os.name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear it if it was not set).
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    /**
     * Supplies the combinations of {@code os.name} strings and the expected boolean
     * outcome. The data mirrors the JSON test cases supplied in the task description.
     */
    private static Stream<Arguments> provideOsNamesForBooleanResult() {
        return Stream.of(// Positive cases (should return true)
        // typical identifier
        Arguments.of("Mac OS X", true), // non‑standard but contains "mac"
        Arguments.of("macOS", true), // all‑upper‑case
        Arguments.of("MAC", true), // Negative cases (should return false)
        // Windows identifier
        Arguments.of("Windows 10", false), // Linux identifier
        Arguments.of("Linux", false), // empty string
        Arguments.of("", false));
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsMac() {
        // given
        System.setProperty("os.name", "Mac OS X");
        // when
        boolean result = EnvUtil.isMacOs();
        // then
        assertTrue(result, "Expected isMacOs() to return true for \"Mac OS X\"");
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsMacInMixedCase() {
        // given
        System.setProperty("os.name", "mAcintosh");
        // when
        boolean result = EnvUtil.isMacOs();
        // then
        assertTrue(result, "Expected isMacOs() to be case‑insensitive and return true for \"mAcintosh\"");
    }

    @Test
    void shouldReturnFalseWhenOsNameDoesNotContainMac() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtil.isMacOs();
        // then
        assertFalse(result, "Expected isMacOs() to return false for a non‑Mac OS");
    }

    @Test
    void shouldReturnFalseWhenOsNameIsEmpty() {
        // given
        System.setProperty("os.name", "");
        // when
        boolean result = EnvUtil.isMacOs();
        // then
        assertFalse(result, "Expected isMacOs() to return false for an empty os.name");
    }

    @Test
    void shouldReturnFalseWhenOsNameIsNull() {
        // given
        // ensures the property is absent → null
        System.clearProperty("os.name");
        // when / then
        // EnvUtil.isMacOs() will call toLowerCase() on a null value and throw NPE.
        // The contract of EnvUtil does not define handling of null, so we assert that
        // a NullPointerException is thrown.
        assertThrows(NullPointerException.class, EnvUtil::isMacOs, "Expected a NullPointerException when os.name is not set");
    }

    /**
     * Parameterized test that checks the boolean result for various {@code os.name}
     * values. All cases where the method should return {@code true} or {@code false}
     * are exercised here.
     */
    @ParameterizedTest(name = "[{index}] os.name=\"{0}\" → expected={1}")
    @MethodSource("provideOsNamesForBooleanResult")
    void shouldDetectMacOsAccordingToSpecification(String osName, boolean expected) {
        // given
        if (osName == null) {
            System.clearProperty("os.name");
        } else {
            System.setProperty("os.name", osName);
        }
        // when
        boolean actual = EnvUtil.isMacOs();
        // then
        assertEquals(expected, actual, () -> String.format("isMacOs() returned %s for os.name=\"%s\" but expected %s", actual, osName, expected));
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the {@code os.name}
     * system property is not set (i.e., {@code null}). This matches the behaviour
     * observed in the original implementation.
     */
    @Test
    void shouldThrowNPEWhenOsNameIsNull() {
        // given
        System.clearProperty("os.name");
        // when / then
        assertThrows(NullPointerException.class, EnvUtil::isMacOs, "Expected NullPointerException when os.name system property is missing");
    }
}
