package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_14_STest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a context and add a couple of status messages
        ContextBase context = new ContextBase();
        // The source object can be any object; we use the test instance itself
        context.getStatusManager().add(new ErrorStatus("Test error occurred", this));
        context.getStatusManager().add(new ErrorStatus("Another problem detected", this));

        // Create the utility that will inspect the context's status list
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert: verify that a regex matching the first message succeeds
        assertTrue("Regex '.*error.*' should match a status message", statusUtil.containsMatch(".*error.*"));

        // Verify that a regex matching the second message also succeeds
        assertTrue("Regex 'Another.*detected' should match a status message", statusUtil.containsMatch("Another.*detected"));

        // Verify that a regex that does not match any message returns false
        assertFalse("Regex 'warning' should not match any status message", statusUtil.containsMatch("warning"));
    }
}
