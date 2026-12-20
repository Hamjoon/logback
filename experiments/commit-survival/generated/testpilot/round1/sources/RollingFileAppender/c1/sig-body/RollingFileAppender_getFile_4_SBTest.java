package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getFile()}.
 */
public class RollingFileAppender_getFile_4_SBTest {

    @Test
    public void testGetFile() {
        // Arrange: create a RollingFileAppender and a mocked RollingPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        String expectedFileName = "logs/app-2023-01-01.log";
        Mockito.when(mockPolicy.getActiveFileName()).thenReturn(expectedFileName);

        // Act: inject the mock policy and invoke getFile()
        appender.setRollingPolicy(mockPolicy);
        String actualFileName = appender.getFile();

        // Assert: the returned file name matches the one supplied by the mock policy
        assertEquals("RollingFileAppender#getFile() should delegate to RollingPolicy#getActiveFileName()",
                     expectedFileName, actualFileName);

        // Verify that the mock was indeed consulted
        Mockito.verify(mockPolicy).getActiveFileName();
    }
}
