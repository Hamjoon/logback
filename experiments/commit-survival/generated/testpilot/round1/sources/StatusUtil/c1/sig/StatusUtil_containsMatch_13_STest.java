package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsMatch_13_STest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a context and populate it with a few status entries
        Context context = new ContextBase();

        // add an INFO level status
        context.getStatusManager().add(new InfoStatus("Initialization complete", this));
        // add a WARN level status
        context.getStatusManager().add(new WarnStatus("Potential issue detected", this));
        // add an ERROR level status
        context.getStatusManager().add(new ErrorStatus("Fatal error occurred", this));

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert: verify that containsMatch correctly identifies matches
        // 1. Matching INFO level message
        assertTrue("Should find INFO level message matching regex",
                statusUtil.containsMatch(CoreConstants.INFO, "Initialization.*"));

        // 2. INFO level should NOT match a WARN message
        assertFalse("INFO level should not match WARN message",
                statusUtil.containsMatch(CoreConstants.INFO, "Potential.*"));

        // 3. Matching WARN level message
        assertTrue("Should find WARN level message matching regex",
                statusUtil.containsMatch(CoreConstants.WARN, "Potential.*"));

        // 4. Matching ERROR level message
        assertTrue("Should find ERROR level message matching regex",
                statusUtil.containsMatch(CoreConstants.ERROR, "Fatal error.*"));

        // 5. No status matches the given regex
        assertFalse("No status should match this regex",
                statusUtil.containsMatch(CoreConstants.ERROR, "No such message"));
    }
}
