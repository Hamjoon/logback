package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtil_containsMatch_13_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a real Context and populate its StatusManager
        Context context = new ContextBase();

        // Add a few status entries with different levels and messages
        context.getStatusManager().add(new InfoStatus("startup complete", this));
        context.getStatusManager().add(new WarnStatus("low memory warning", this));
        context.getStatusManager().add(new ErrorStatus("failed to start", this));

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert

        // 1. Should find a WARN level message that matches the regex "low.*"
        assertTrue("Expected to find a WARN level match for regex \"low.*\"",
                statusUtil.containsMatch(Status.WARN, "low.*"));

        // 2. Should NOT find an ERROR level message that matches the regex "startup"
        //    because the only "startup" message is INFO level.
        assertFalse("Did not expect to find an ERROR level match for regex \"startup\"",
                statusUtil.containsMatch(Status.ERROR, "startup"));

        // 3. Should find an INFO level message that matches the regex "startup"
        assertTrue("Expected to find an INFO level match for regex \"startup\"",
                statusUtil.containsMatch(Status.INFO, "startup"));

        // 4. Regex that does not match any message at any level
        assertFalse("Did not expect any match for regex \"nonexistent\" at INFO level",
                statusUtil.containsMatch(Status.INFO, "nonexistent"));
    }
}
