package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link EnvUtil#isJDK18OrHigher()}.
 *
 * The method internally relies on the {@code java.version} system property,
 * therefore each test sets this property to a desired value and restores the
 * original value afterwards.
 */
@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK18OrHigher_Test{

    /** Original value of {@code java.version} that will be restored after each test. */
    private static String originalJavaVersion;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original system property once for the whole test run.
        originalJavaVersion = System.getProperty("java.version");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is restored when the whole suite finishes.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation needed beyond what each test does itself.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the property to the value captured in @BeforeAll so that tests are
        // isolated from each other.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @Test
    void whenJavaVersionIs18_thenIsJDK18OrHigherReturnsTrue() {
        System.setProperty("java.version", "18.0.0");
        assertTrue(EnvUtil.isJDK18OrHigher(),
                "JDK 18.0.0 should be reported as JDK 18 or higher");
    }

    @Test
    void whenJavaVersionIs18_3Plus_thenIsJDK18OrHigherReturnsTrue() {
        System.setProperty("java.version", "18.3+xx");
        assertTrue(EnvUtil.isJDK18OrHigher(),
                "JDK 18.3+xx should be reported as JDK 18 or higher");
    }

    @Test
    void whenJavaVersionIs21_thenIsJDK18OrHigherReturnsTrue() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK18OrHigher(),
                "JDK 21 should be reported as JDK 18 or higher");
    }

    @Test
    void whenJavaVersionIs17_thenIsJDK18OrHigherReturnsFalse() {
        System.setProperty("java.version", "17.0.2");
        assertFalse(EnvUtil.isJDK18OrHigher(),
                "JDK 17 should NOT be reported as JDK 18 or higher");
    }

    @Test
    void whenJavaVersionIs11_thenIsJDK18OrHigherReturnsFalse() {
        System.setProperty("java.version", "11");
        assertFalse(EnvUtil.isJDK18OrHigher(),
                "JDK 11 should NOT be reported as JDK 18 or higher");
    }

    @Test
    void whenJavaVersionIs1_8_thenIsJDK18OrHigherReturnsFalse() {
        System.setProperty("java.version", "1.8.0_345");
        assertFalse(EnvUtil.isJDK18OrHigher(),
                "Legacy JDK 1.8 should NOT be reported as JDK 18 or higher");
    }

    @Test
    void whenJavaVersionIsMalformed_thenIsJDK18OrHigherReturnsFalse() {
        // The EnvUtil implementation falls back to 0 when it cannot parse the version.
        System.setProperty("java.version", "bogus-version");
        assertFalse(EnvUtil.isJDK18OrHigher(),
                "A malformed version string should be treated as lower than 18");
    }
}