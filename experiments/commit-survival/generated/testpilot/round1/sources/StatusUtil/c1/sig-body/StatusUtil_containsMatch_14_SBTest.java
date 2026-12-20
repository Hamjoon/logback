package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StatusUtil_containsMatch_14_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a real StatusManager and populate it with a few Status objects
        BasicStatusManager statusManager = new BasicStatusManager();
        statusManager.add(new InfoStatus("hello world", this));
        statusManager.add(new InfoStatus("goodbye", this));

        // Mock a Context to return the prepared StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // Create the StatusUtil under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act & Assert: a regex that matches an existing message should return true
        assertTrue("Regex 'hello' should match a status message", statusUtil.containsMatch("hello"));

        // Act & Assert: a regex that does not match any message should return false
        assertFalse("Regex 'foo' should not match any status message", statusUtil.containsMatch("foo"));
    }
}
