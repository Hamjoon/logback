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
        // Prepare a real StatusManager with a few Status entries
        BasicStatusManager statusManager = new BasicStatusManager();
        statusManager.add(new InfoStatus("abc123", this));
        statusManager.add(new InfoStatus("abc456", this));
        statusManager.add(new InfoStatus("def789", this));

        // Mock a Context to return the prepared StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // Create the StatusUtil under test
        StatusUtil util = new StatusUtil(mockContext);

        // Verify that the regex "^abc" matches the two "abc..." messages
        int abcCount = util.matchCount("^abc");
        assertEquals("Expected two status messages starting with 'abc'", 2, abcCount);

        // Verify that the regex "^def" matches the single "def..." message
        int defCount = util.matchCount("^def");
        assertEquals("Expected one status message starting with 'def'", 1, defCount);

        // Verify that a non‑matching regex yields zero matches
        int xyzCount = util.matchCount("^xyz");
        assertEquals("Expected no status messages starting with 'xyz'", 0, xyzCount);
    }
}
