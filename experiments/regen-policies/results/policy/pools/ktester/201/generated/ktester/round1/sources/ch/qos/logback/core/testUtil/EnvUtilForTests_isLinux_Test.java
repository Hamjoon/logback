package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EnvUtilForTests_isLinux_Test {

    private static String originalOsName;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original value once for the whole test run.
        originalOsName = System.getProperty("os.name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the OS name after each test to avoid side‑effects.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is put back for any subsequent code.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @Test
    void givenLinuxInOsName_whenIsLinuxCalled_thenReturnsTrue() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertTrue(result, "isLinux() should return true when os.name contains \"Linux\"");
    }

    @Test
    void givenNonLinuxInOsName_whenIsLinuxCalled_thenReturnsFalse() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertFalse(result, "isLinux() should return false when os.name does not contain \"Linux\"");
    }

    @Test
    void givenLinuxSubstringInComplexOsName_whenIsLinuxCalled_thenReturnsTrue() {
        // given
        System.setProperty("os.name", "MyCustom Linux Distribution");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertTrue(result, "isLinux() should return true when os.name contains \"Linux\" as a substring");
    }

    @ParameterizedTest(name = "[{index}] os.name=\"{0}\" → expected={1}")
    @CsvSource({ // exact match (already covered but kept for completeness)
    "'Linux', true", // starts with Linux
    "'LinuxMint', true", // ends with Linux
    "'MyCustomLinux', true", // contains Linux in the middle (already covered)
    "'Ubuntu Linux 20.04', true", // non‑Linux value
    "'Windows 10', false", // lower‑case linux (case‑sensitive check)
    "'linux', false", // empty string
    "'', false" })
    void givenVariousOsNames_whenIsLinuxCalled_thenReturnsExpected(String osName, boolean expected) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        if (expected) {
            assertTrue(result, () -> "Expected true for os.name='" + osName + "' but got false.");
        } else {
            assertFalse(result, () -> "Expected false for os.name='" + osName + "' but got true.");
        }
    }

    @Test
    void givenNullOsName_whenIsLinuxCalled_thenThrowsNullPointerException() {
        // given: put a null value into the system properties map.
        System.getProperties().put("os.name", null);
        // when / then
        assertThrows(NullPointerException.class, EnvUtilForTests::isLinux, "Calling isLinux() with os.name == null should throw NullPointerException");
    }
}
