package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StatusUtil#matchCount(String)}.
 */
public class StatusUtil_matchCount_16_SBTest {

    @Test
    public void testMatchCount() {
        // ----- arrange -------------------------------------------------------
        // Mock three Status objects with different messages.
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("error occurred while processing");
        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getMessage()).thenReturn("warning: low memory");
        Status status3 = Mockito.mock(Status.class);
        Mockito.when(status3.getMessage()).thenReturn("error: disk full");

        // Mock the StatusManager to return the above list.
        StatusManager mockSm = Mockito.mock(StatusManager.class);
        List<Status> statusList = Arrays.asList(status1, status2, status3);
        Mockito.when(mockSm.getCopyOfStatusList()).thenReturn(statusList);

        // Create a Context and inject the mocked StatusManager.
        ContextBase context = new ContextBase();
        context.setStatusManager(mockSm);

        // Create the StatusUtil instance under test.
        StatusUtil statusUtil = new StatusUtil((Context) context);

        // ----- act -----------------------------------------------------------
        int count = statusUtil.matchCount("^error");

        // ----- assert --------------------------------------------------------
        // Two messages start with "error", so the count should be 2.
        assertEquals("Expected two status messages to match the regex '^error'", 2, count);
    }
}
