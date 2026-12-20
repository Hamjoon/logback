package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a dummy FileAppender that will act as the parent of the policy
        FileAppender<ILoggingEvent> parentAppender = new FileAppender<>();
        parentAppender.setContext(new ContextBase());
        // the file that the appender writes to – this is what getActiveFileName() should return
        String activeFile = "logs/app.log";
        parentAppender.setFile(activeFile);
        parentAppender.start();

        // Create and configure the FixedWindowRollingPolicy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        policy.setParent(parentAppender);               // <-- required to avoid NPE
        policy.setFileNamePattern("logs/app-%i.log");   // pattern containing %i
        policy.setMinIndex(1);
        policy.setMaxIndex(5);
        policy.start();

        // Act: retrieve the active file name from the policy
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name must be the same as the file set on the parent appender
        assertEquals("The active file name should match the file set on the parent appender",
                     activeFile, activeFileName);
    }
}
