package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBDTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create the rolling policy and a mock parent appender
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = mock(FileAppender.class);
        String expectedFileName = "logs/app.log";

        // Stub the parent appender to return a known file name
        when(mockAppender.getFile()).thenReturn(expectedFileName);

        // Wire the mock parent into the policy
        policy.setParent(mockAppender);

        // A RollingPolicy needs a Context before it can be started.
        // Using a simple ContextBase is sufficient for the test.
        Context context = new ContextBase();
        policy.setContext(context);

        // Start the policy so that it initialises its internal state
        policy.start();

        // Act: retrieve the active file name from the policy
        String actualFileName = policy.getActiveFileName();

        // Assert: it should be exactly the file name supplied by the parent
        assertEquals("The active file name should match the parent's raw file property",
                     expectedFileName, actualFileName);
    }
}
