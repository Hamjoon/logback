package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvUtil#isJDK21OrHigher()}.
 *
 * The test uses Mockito's ability to mock static methods (requires mockito‑inline on the
 * test classpath) to control the value returned by {@code System.getProperty("java.version")}.
 * Both a version that should be recognised as JDK 21+ and a version that should be
 * recognised as lower are exercised within a single {@code @Test} method, as required.
 */
public class EnvUtil_isJDK21OrHigher_8_SBTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Mock System.getProperty to return a JDK‑21 version string.
        try (MockedStatic<System> systemMock = Mockito.mockStatic(System.class)) {
            systemMock.when(() -> System.getProperty("java.version")).thenReturn("21.0.0");
            assertTrue("Expected true for JDK 21 version string", EnvUtil.isJDK21OrHigher());

            // Change the mock to return a JDK‑20 version string.
            systemMock.when(() -> System.getProperty("java.version")).thenReturn("20.0.0");
            assertFalse("Expected false for JDK 20 version string", EnvUtil.isJDK21OrHigher());
        }
    }
}
