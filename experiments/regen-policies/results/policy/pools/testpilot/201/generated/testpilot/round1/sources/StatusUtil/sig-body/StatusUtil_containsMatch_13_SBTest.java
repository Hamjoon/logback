package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#containsMatch(int, String)}.
 */
public class StatusUtil_containsMatch_13_SBTest {

    @Test
    public void testContainsMatch() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that returns a mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create two mock Status objects
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(CoreConstants.ERROR_INT);
        Mockito.when(errorStatus.getMessage()).thenReturn("Error occurred while processing");

        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(CoreConstants.INFO_INT);
        Mockito.when(infoStatus.getMessage()).thenReturn("Normal operation");

        // The StatusManager should return a copy of the list containing the above statuses
        List<Status> statusList = new ArrayList<>();
        statusList.add(errorStatus);
        statusList.add(infoStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act & assert ---------------------------------------------------
        // 1. A matching error message at the ERROR level should be found
        assertTrue("Expected a matching ERROR status", statusUtil.containsMatch(CoreConstants.ERROR_INT, "Error.*"));

        // 2. The same regex should NOT match when we ask for a higher level (e.g., WARN)
        assertFalse("Should not match when required level is higher than the status level",
                statusUtil.containsMatch(CoreConstants.WARN_INT, "Error.*"));

        // 3. A regex that does not match any message should return false
        assertFalse("No status message matches the given regex",
                statusUtil.containsMatch(CoreConstants.INFO_INT, "Non‑existent.*"));
    }
}
