package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class RollingFileAppender_getFile_4_SBTest {

    @Test
    public void testGetFile() {
        // Arrange: create a RollingFileAppender and a mocked RollingPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        String expectedFileName = "test.log";

        // Stub the RollingPolicy to return a known active file name
        Mockito.when(mockPolicy.getActiveFileName()).thenReturn(expectedFileName);

        // Inject the mocked RollingPolicy into the appender
        appender.setRollingPolicy(mockPolicy);

        // Act: retrieve the file name via getFile()
        String actualFileName = appender.getFile();

        // Assert: the returned file name matches the stubbed value
        assertEquals("The RollingFileAppender should delegate to RollingPolicy.getActiveFileName()", 
                     expectedFileName, actualFileName);

        // Verify that the appender indeed called the RollingPolicy method
        Mockito.verify(mockPolicy).getActiveFileName();
    }
}
