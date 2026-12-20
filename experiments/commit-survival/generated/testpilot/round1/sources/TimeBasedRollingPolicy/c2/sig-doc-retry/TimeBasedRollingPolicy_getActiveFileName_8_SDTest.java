package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Date;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SDTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange ------------------------------------------------------------
        // Create a mock parent appender whose file name is not set (null)
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> parent = Mockito.mock(RollingFileAppender.class);
        Mockito.when(parent.getFile()).thenReturn(null);

        // Set up Logback context (use ContextBase which is available in logback-core)
        ContextBase context = new ContextBase();

        // Define a file name pattern that contains a date token
        String pattern = "test-%d{yyyy-MM-dd}.log";

        // Initialise the rolling policy
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
        policy.setParent(parent);
        policy.setFileNamePattern(pattern);
        // No compression, default settings are fine
        policy.start();

        // Act ----------------------------------------------------------------
        String activeFileName = policy.getActiveFileName();

        // Compute the expected file name using the same pattern logic
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        String expected = fnp.convert(new Date());

        // Assert -------------------------------------------------------------
        assertNotNull("Active file name should not be null", activeFileName);
        assertEquals(
                "Active file name should be derived from the pattern when parent file name is null",
                expected,
                activeFileName
        );

        // Clean up
        policy.stop();
    }
}
