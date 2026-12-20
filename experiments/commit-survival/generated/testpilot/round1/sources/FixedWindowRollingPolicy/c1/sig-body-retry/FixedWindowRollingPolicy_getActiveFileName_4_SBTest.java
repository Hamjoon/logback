package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FileAppender that will act as the parent of the policy
        FileAppender<Object> parentAppender = new FileAppender<>();
        parentAppender.setContext(new ContextBase());
        parentAppender.setFile("logs/app.log");   // the actual active file
        parentAppender.start();

        // Create and configure the FixedWindowRollingPolicy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        policy.setParent(parentAppender);               // <-- required for start()
        policy.setFileNamePattern("logs/app.%i.log");   // pattern containing %i
        policy.setMinIndex(1);
        policy.setMaxIndex(5);
        policy.start();                                   // now safe – parent is set

        // Act: retrieve the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should be the pattern with the %i token removed
        String expectedActiveFileName = "logs/app.log";
        assertEquals("Active file name should be the raw file property derived from the pattern",
                     expectedActiveFileName, activeFileName);
    }
}
