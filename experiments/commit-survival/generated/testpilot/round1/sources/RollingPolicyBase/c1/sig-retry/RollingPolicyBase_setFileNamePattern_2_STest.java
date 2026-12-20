package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#setFileNamePattern(String)}.
 */
public class RollingPolicyBase_setFileNamePattern_2_STest {

    @Test
    public void testSetFileNamePattern() {
        // Arrange: create a mock Context and a concrete instance of RollingPolicyBase
        Context mockContext = Mockito.mock(Context.class);
        RollingPolicyBase rollingPolicy = new RollingPolicyBase() {
            @Override
            public String getActiveFileName() {
                // For the purpose of this test we can simply return null.
                return null;
            }

            @Override
            public void setParent(FileAppender<?> parent) {
                // No‑op for this test.
            }

            @Override
            public FileAppender<?> getParent() {
                return null;
            }
        };
        rollingPolicy.setContext(mockContext);

        // Act: set a non‑null file name pattern
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rollingPolicy.setFileNamePattern(pattern);

        // Assert: the internal pattern string is stored correctly
        String storedPattern = rollingPolicy.getFileNamePattern();
        assertNotNull("FileNamePattern should not be null after setting a valid pattern", storedPattern);
        assertEquals("FileNamePattern's string representation should match the supplied pattern",
                     pattern, storedPattern);

        // Act: set the pattern to null
        rollingPolicy.setFileNamePattern(null);

        // Assert: the internal pattern should be cleared
        assertNull("FileNamePattern should be null after setting a null pattern",
                   rollingPolicy.getFileNamePattern());
    }
}
