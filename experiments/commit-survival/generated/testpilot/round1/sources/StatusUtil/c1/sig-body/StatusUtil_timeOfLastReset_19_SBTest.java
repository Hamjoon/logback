package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class StatusUtil_timeOfLastReset_19_SBTest {

    @Test
    public void testTimeOfLastReset() {
        /* -------------------------------------------------
         * Scenario 1 – a reset message is present; the method
         * should return the timestamp of the *last* such
         * message (i.e. the one closest to the end of the list).
         * ------------------------------------------------- */
        Context ctx1 = Mockito.mock(Context.class);
        StatusManager sm1 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx1.getStatusManager()).thenReturn(sm1);

        Status s1 = Mockito.mock(Status.class);
        Mockito.when(s1.getMessage()).thenReturn("first");
        Mockito.when(s1.getTimestamp()).thenReturn(1000L);

        Status s2 = Mockito.mock(Status.class);
        Mockito.when(s2.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(s2.getTimestamp()).thenReturn(2000L);

        Status s3 = Mockito.mock(Status.class);
        Mockito.when(s3.getMessage()).thenReturn("last");
        Mockito.when(s3.getTimestamp()).thenReturn(3000L);

        List<Status> list1 = Arrays.asList(s1, s2, s3);
        Mockito.when(sm1.getCopyOfStatusList()).thenReturn(list1);

        StatusUtil util1 = new StatusUtil(ctx1);
        long ts1 = util1.timeOfLastReset();
        assertEquals(2000L, ts1);

        /* -------------------------------------------------
         * Scenario 2 – the list contains no reset message.
         * The method must return -1.
         * ------------------------------------------------- */
        Context ctx2 = Mockito.mock(Context.class);
        StatusManager sm2 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx2.getStatusManager()).thenReturn(sm2);

        Status s4 = Mockito.mock(Status.class);
        Mockito.when(s4.getMessage()).thenReturn("no‑reset");
        Mockito.when(s4.getTimestamp()).thenReturn(4000L);

        List<Status> list2 = Collections.singletonList(s4);
        Mockito.when(sm2.getCopyOfStatusList()).thenReturn(list2);

        StatusUtil util2 = new StatusUtil(ctx2);
        long ts2 = util2.timeOfLastReset();
        assertEquals(-1L, ts2);

        /* -------------------------------------------------
         * Scenario 3 – the status manager returns null.
         * The method must also return -1.
         * ------------------------------------------------- */
        Context ctx3 = Mockito.mock(Context.class);
        StatusManager sm3 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx3.getStatusManager()).thenReturn(sm3);
        Mockito.when(sm3.getCopyOfStatusList()).thenReturn(null);

        StatusUtil util3 = new StatusUtil(ctx3);
        long ts3 = util3.timeOfLastReset();
        assertEquals(-1L, ts3);
    }
}
