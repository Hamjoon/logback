package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_SBTest {

    @Test
    public void testTimeOfLastReset() {
        // ----- set up mocks -------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- first scenario: a reset message is present --------------------
        // create three mock Status objects
        Status s1 = Mockito.mock(Status.class);
        Mockito.when(s1.getMessage()).thenReturn("first message");
        Mockito.when(s1.getTimestamp()).thenReturn(1_000L);

        Status s2 = Mockito.mock(Status.class);
        Mockito.when(s2.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(s2.getTimestamp()).thenReturn(2_000L); // expected result

        Status s3 = Mockito.mock(Status.class);
        Mockito.when(s3.getMessage()).thenReturn("last message");
        Mockito.when(s3.getTimestamp()).thenReturn(3_000L);

        List<Status> listWithReset = new ArrayList<>();
        listWithReset.add(s1);
        listWithReset.add(s2);
        listWithReset.add(s3);

        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(listWithReset);

        StatusUtil utilWithReset = new StatusUtil(context);
        long tsReset = utilWithReset.timeOfLastReset();

        assertEquals("Should return the timestamp of the last reset message", 2_000L, tsReset);

        // ----- second scenario: no reset message ----------------------------
        List<Status> listWithoutReset = new ArrayList<>();
        listWithoutReset.add(s1);
        listWithoutReset.add(s3); // only non‑reset messages

        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(listWithoutReset);

        StatusUtil utilWithoutReset = new StatusUtil(context);
        long tsNoReset = utilWithoutReset.timeOfLastReset();

        assertEquals("Should return -1 when no reset message is present", -1L, tsNoReset);
    }
}
