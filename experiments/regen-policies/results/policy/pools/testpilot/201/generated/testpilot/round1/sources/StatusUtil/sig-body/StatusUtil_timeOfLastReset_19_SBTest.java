package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class StatusUtil_timeOfLastReset_19_SBTest {

    @Test
    public void testTimeOfLastReset() {
        // ----- arrange -------------------------------------------------------
        // mock a status that represents a reset event
        long expectedTimestamp = 123456L;
        Status resetStatus = Mockito.mock(Status.class);
        Mockito.when(resetStatus.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(resetStatus.getTimestamp()).thenReturn(expectedTimestamp);

        // mock a normal status (non‑reset)
        Status normalStatus = Mockito.mock(Status.class);
        Mockito.when(normalStatus.getMessage()).thenReturn("normal message");

        // list containing a reset status (should be found)
        List<Status> listWithReset = new ArrayList<>();
        listWithReset.add(normalStatus);
        listWithReset.add(resetStatus); // last element – will be examined first

        // list without any reset status (should return -1)
        List<Status> listWithoutReset = new ArrayList<>();
        listWithoutReset.add(normalStatus);

        // mock the StatusManager to return the two lists on successive calls
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList())
                .thenReturn(listWithReset)   // first call
                .thenReturn(listWithoutReset); // second call

        // mock the Context to provide the mocked StatusManager
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(sm);

        // create the object under test
        StatusUtil util = new StatusUtil(ctx);

        // ----- act & assert --------------------------------------------------
        // first invocation – reset present
        long actualTimestamp = util.timeOfLastReset();
        assertEquals("Timestamp should match the reset status timestamp", expectedTimestamp, actualTimestamp);

        // second invocation – no reset present
        long noReset = util.timeOfLastReset();
        assertEquals("When no reset message is present, -1 should be returned", -1L, noReset);
    }
}
