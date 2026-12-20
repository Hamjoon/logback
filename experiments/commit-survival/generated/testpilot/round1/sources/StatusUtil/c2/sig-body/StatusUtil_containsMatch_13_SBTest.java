package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsMatch_13_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a context and populate it with a few status entries
        Context context = new ContextBase();
        // The source object can be any non‑null object; we use the test class itself
        Object source = this;

        // Add an INFO level status
        context.getStatusManager().add(new InfoStatus("Initialization complete", source));
        // Add an ERROR level status
        context.getStatusManager().add(new ErrorStatus("Fatal error while starting", source));

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert:
        // 1. The ERROR level status should be found when searching for the word "Fatal"
        assertTrue("Expected to find an ERROR level status matching regex 'Fatal.*'",
                statusUtil.containsMatch(CoreConstants.ERROR, "Fatal.*"));

        // 2. The INFO level status should be found when searching at INFO level
        assertTrue("Expected to find an INFO level status matching regex 'Initialization.*'",
                statusUtil.containsMatch(CoreConstants.INFO, "Initialization.*"));

        // 3. Searching for a non‑existent pattern should return false
        assertFalse("Did not expect to find any status matching regex 'NonExistent'",
                statusUtil.containsMatch(CoreConstants.DEBUG, "NonExistent"));

        // 4. A higher level (ERROR) should also match a lower‑level request (INFO) if the regex matches
        assertTrue("ERROR status should be considered when searching at INFO level with matching regex",
                statusUtil.containsMatch(CoreConstants.INFO, "Fatal.*"));
    }
}
