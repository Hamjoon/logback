package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StatusUtil_matchCount_16_SBTest {

    @Test
    public void testMatchCount() {
        // Arrange: create a real StatusManager and populate it with a few Status objects
        BasicStatusManager sm = new BasicStatusManager();
        sm.add(new InfoStatus("abc123", this));
        sm.add(new InfoStatus("abcd", this));
        sm.add(new InfoStatus("xyz", this));

        // Mock a Context that returns the prepared StatusManager
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(sm);

        // Create the StatusUtil under test
        StatusUtil util = new StatusUtil(context);

        // Act & Assert: verify matchCount for different regular expressions
        assertEquals("Two messages start with 'abc'", 2, util.matchCount("^abc"));
        assertEquals("One message ends with 'xyz'", 1, util.matchCount("xyz$"));
        assertEquals("No message matches 'nope'", 0, util.matchCount("nope"));
    }
}
