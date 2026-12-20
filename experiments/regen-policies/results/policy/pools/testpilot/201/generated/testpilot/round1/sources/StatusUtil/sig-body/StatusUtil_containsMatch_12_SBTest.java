package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_12_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange – create a context and a StatusUtil bound to it
        Context context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // Add a couple of status entries with different levels and messages
        statusUtil.getContext().getStatusManager().add(new InfoStatus("TestMessage123", this));
        statusUtil.getContext().getStatusManager().add(new ErrorStatus("ErrorOccurred", this));

        // Act & Assert – positive match (level INFO, regex matches message)
        assertTrue("Should find a matching INFO status", 
                statusUtil.containsMatch(0L, CoreConstants.INFO_INT, "TestMessage\\d+"));

        // Act & Assert – level mismatch (looking for WARN, but only INFO and ERROR are present)
        assertFalse("Should not match when level differs", 
                statusUtil.containsMatch(0L, CoreConstants.WARN_INT, "TestMessage\\d+"));

        // Act & Assert – regex does not match any message
        assertFalse("Should not match when regex does not fit any message", 
                statusUtil.containsMatch(0L, CoreConstants.INFO_INT, "NoMatch"));

        // Act & Assert – threshold excludes the added statuses (future timestamp)
        long futureThreshold = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
        assertFalse("Should not match when all statuses are older than the threshold", 
                statusUtil.containsMatch(futureThreshold, CoreConstants.INFO_INT, "TestMessage\\d+"));
    }
}
