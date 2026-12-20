package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create the policy and a mocked parent appender
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> mockParent = mock(RollingFileAppender.class);
        String expectedFileName = "logs/app.log";

        // The parent appender should return a known active file name
        when(mockParent.getFile()).thenReturn(expectedFileName);
        // Some internal calls may request the parent's context; provide a dummy one
        when(mockParent.getContext()).thenReturn(new ContextBase());

        // The policy needs a context and a valid file name pattern before it can start
        policy.setContext(new ContextBase());
        policy.setParent(mockParent);
        policy.setFileNamePattern("logs/app.%i.log"); // any syntactically correct pattern

        // Act: start the policy (initialises internal state) and retrieve the active file name
        policy.start();
        String actualFileName = policy.getActiveFileName();

        // Assert: the returned name must be exactly the one supplied by the parent
        assertEquals("The active file name should be delegated to the parent appender",
                     expectedFileName, actualFileName);
    }
}
