package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK21OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property for restoration.
     */
    private String savedVersion;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current system property value before each test.
        savedVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear it if it was originally absent).
        if (savedVersion != null) {
            System.setProperty("java.version", savedVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @Test
    void whenVersionIsExactly21_thenTrue() {
        System.setProperty("java.version", "21");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=\"21\"");
    }

    @Test
    void whenVersionIs21WithPatch_thenTrue() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=\"21.0.1\"");
    }

    @Test
    void whenVersionIsHigherThan21_thenTrue() {
        System.setProperty("java.version", "22");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=\"22\"");
    }

    @Test
    void whenVersionIsJustBelow21_thenFalse() {
        System.setProperty("java.version", "20");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for java.version=\"20\"");
    }

    @Test
    void whenVersionIsJustBelow21WithPatch_thenFalse() {
        System.setProperty("java.version", "20.0.5");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for java.version=\"20.0.5\"");
    }

    @Test
    void whenVersionPropertyIsMissing_thenFalse() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false when java.version property is not set");
    }

    @Test
    void whenVersionIsNonNumeric_thenFalse() {
        System.setProperty("java.version", "bogus");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for non‑numeric java.version value");
    }

    @Test
    void whenGetJDKVersionThrowsException_thenFalse() {
        // Even though the system property looks valid, we force the internal
        // helper to throw so that we can verify the catch‑and‑return‑false path.
        System.setProperty("java.version", "21");
        // Mock static methods of EnvUtil, delegating all calls to the real
        // implementation except for getJDKVersion, which we make throw.
        try (MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> EnvUtil.getJDKVersion(Mockito.anyString())).thenThrow(new RuntimeException("simulated parsing failure"));
            // The method under test should swallow the exception and return false.
            assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false when getJDKVersion throws an exception");
        }
    }
}
