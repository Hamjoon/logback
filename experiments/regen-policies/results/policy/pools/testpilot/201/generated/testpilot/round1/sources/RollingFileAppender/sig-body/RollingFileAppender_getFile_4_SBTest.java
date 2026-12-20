package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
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
        // Arrange: create the appender and a mocked RollingPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        String expectedFileName = "logs/app.log";

        // Define the behavior of the mock
        Mockito.when(mockPolicy.getActiveFileName()).thenReturn(expectedFileName);

        // Inject the mock into the appender
        appender.setRollingPolicy(mockPolicy);

        // Act: invoke the method under test
        String actualFileName = appender.getFile();

        // Assert: the returned file name matches the mock's active file name
        assertEquals("The file name returned by getFile() should be the active file name from the rolling policy",
                     expectedFileName, actualFileName);

        // Verify that the appender indeed queried the rolling policy
        Mockito.verify(mockPolicy).getActiveFileName();
    }
}
