package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#containsMatch(long, int, String)}.
 */
public class StatusUtil_containsMatch_12_STest {

    @Test
    public void testContainsMatch() {
        // ------------------------------------------------------------
        // Arrange – mock a Context and its StatusManager with a single
        // Status entry whose message is "Test error occurred" and level
        // is Status.ERROR.
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Use a concrete Status implementation (ErrorStatus). It records the
        // current time as its timestamp, which will be > 0L.
        ErrorStatus status = new ErrorStatus("Test error occurred", null);
        List<Status> statusList = new ArrayList<>();
        statusList.add(status);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // The utility under test.
        StatusUtil util = new StatusUtil(mockContext);

        // ------------------------------------------------------------
        // Act & Assert – positive match: timestamp > 0, level >= ERROR,
        // and message matches the regex "error".
        // ------------------------------------------------------------
        assertTrue("Expected a matching status to be found",
                util.containsMatch(0L, Status.ERROR, "error"));

        // ------------------------------------------------------------
        // Act & Assert – negative match on regex: no status contains "warning".
        // ------------------------------------------------------------
        assertFalse("Expected no matching status for regex 'warning'",
                util.containsMatch(0L, Status.ERROR, "warning"));

        // ------------------------------------------------------------
        // Act & Assert – negative match on level: request a higher level
        // than the status we have (ERROR). Should return false.
        // ------------------------------------------------------------
        int higherThanError = Status.ERROR + 1; // any value > ERROR
        assertFalse("Expected no matching status for a higher level than ERROR",
                util.containsMatch(0L, higherThanError, "error"));
    }
}
