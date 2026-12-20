package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_SDTest {

    @Test
    public void testTimeOfLastReset() {
        // ----- set‑up mocks -------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // a generic status (non‑reset)
        Status genericStatus = Mockito.mock(Status.class);

        // a mocked ResetStatus that will return a known timestamp
        ResetStatus resetStatus = Mockito.mock(ResetStatus.class);
        long expectedResetTime = 123456789L;
        Mockito.when(resetStatus.getDate()).thenReturn(expectedResetTime);

        // ----- scenario 1: list contains a ResetStatus ----------------------
        List<Status> statusListWithReset = new ArrayList<>();
        statusListWithReset.add(genericStatus);   // earlier entry
        statusListWithReset.add(resetStatus);    // last entry – the reset we care about
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusListWithReset);

        StatusUtil util = new StatusUtil(context);
        long actualResetTime = util.timeOfLastReset();

        assertEquals("Should return the timestamp of the last ResetStatus",
                     expectedResetTime, actualResetTime);

        // ----- scenario 2: list does NOT contain a ResetStatus ---------------
        List<Status> statusListWithoutReset = new ArrayList<>();
        statusListWithoutReset.add(genericStatus);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusListWithoutReset);

        long actualNoReset = util.timeOfLastReset();

        assertEquals("When no ResetStatus is present, -1 should be returned",
                     -1L, actualNoReset);
    }
}
