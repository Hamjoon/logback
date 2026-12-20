package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FixedWindowRollingPolicy and a mocked parent appender
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> mockParent = mock(RollingFileAppender.class);
        // The parent appender should return a known active file name
        String expectedFileName = "logs/app.log";
        when(mockParent.getFile()).thenReturn(expectedFileName);

        // Wire the mock parent into the policy
        policy.setParent(mockParent);

        // Act: retrieve the active file name from the policy
        String actualFileName = policy.getActiveFileName();

        // Assert: the returned name must be exactly the one supplied by the parent
        assertEquals("The active file name should be delegated to the parent appender",
                     expectedFileName, actualFileName);
    }
}
