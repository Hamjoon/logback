package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isWindows_Test {

    private static String originalOsName;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original OS name once for the whole test run
        originalOsName = System.getProperty("os.name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the OS name after each test to avoid side‑effects
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is put back at the very end
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @Test
    void whenOsNameStartsWithWindows_thenTrue() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows(), "Expected true for OS name 'Windows 10'");
        System.setProperty("os.name", "Windows");
        assertTrue(EnvUtil.isWindows(), "Expected true for OS name exactly 'Windows'");
        System.setProperty("os.name", "WindowsServer2019");
        assertTrue(EnvUtil.isWindows(), "Expected true for OS name 'WindowsServer2019'");
    }

    @Test
    void whenOsNameDoesNotStartWithWindows_thenFalse() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows(), "Expected false for OS name 'Linux'");
        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows(), "Expected false for OS name 'Mac OS X'");
        // case‑sensitive check
        System.setProperty("os.name", "windows 10");
        assertFalse(EnvUtil.isWindows(), "Expected false for lower‑case 'windows 10'");
        System.setProperty("os.name", "Win");
        assertFalse(EnvUtil.isWindows(), "Expected false for OS name 'Win'");
    }

    @Test
    void whenOsNameIsNull_thenThrowsNullPointerException() {
        // Remove the property entirely – System.getProperty will return null
        System.clearProperty("os.name");
        assertThrows(NullPointerException.class, EnvUtil::isWindows, "Expected NullPointerException when os.name is null");
    }

    @Test
    void whenOsNamePropertyNotSet_thenThrowsNullPointerException() {
        // Explicitly clear the property to simulate "not set"
        System.clearProperty("os.name");
        assertThrows(NullPointerException.class, EnvUtil::isWindows, "Expected NullPointerException when os.name property is absent");
    }
}