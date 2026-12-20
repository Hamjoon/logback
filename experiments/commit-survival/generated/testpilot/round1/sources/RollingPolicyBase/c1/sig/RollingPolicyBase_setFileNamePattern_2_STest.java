package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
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
        RollingPolicyBase rollingPolicy = new RollingPolicyBase() { };
        rollingPolicy.setContext(mockContext);

        // Act: set a non‑null file name pattern
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rollingPolicy.setFileNamePattern(pattern);

        // Assert: the internal FileNamePattern is created and reflects the supplied string
        FileNamePattern fnp = rollingPolicy.getFileNamePattern();
        assertNotNull("FileNamePattern should not be null after setting a valid pattern", fnp);
        assertEquals("FileNamePattern's string representation should match the supplied pattern",
                     pattern, fnp.toString());

        // Act: set the pattern to null
        rollingPolicy.setFileNamePattern(null);

        // Assert: the internal FileNamePattern should be cleared
        assertNull("FileNamePattern should be null after setting a null pattern",
                   rollingPolicy.getFileNamePattern());
    }
}
