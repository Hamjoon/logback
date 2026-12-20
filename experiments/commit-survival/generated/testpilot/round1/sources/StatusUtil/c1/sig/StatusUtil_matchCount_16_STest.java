package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#matchCount(String)}.
 */
public class StatusUtil_matchCount_16_STest {

    @Test
    public void testMatchCount() {
        // ----- arrange -------------------------------------------------------
        // Create a few Status objects with known messages.
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("alpha", null));
        statusList.add(new InfoStatus("beta", null));
        statusList.add(new InfoStatus("alphabet", null));

        // Mock the StatusManager to return the above list.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Mock the Context to return the mocked StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the StatusUtil instance under test.
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act -----------------------------------------------------------
        // Use a regex that matches "alpha" and "alphabet" (but not "beta").
        int matchCount = statusUtil.matchCount("alpha.*");

        // ----- assert --------------------------------------------------------
        // Expect exactly two matches.
        assertEquals(2, matchCount);
    }
}
