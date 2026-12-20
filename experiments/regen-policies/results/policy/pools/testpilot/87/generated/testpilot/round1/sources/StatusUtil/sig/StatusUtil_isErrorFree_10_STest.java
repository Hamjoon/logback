package ch.qos.logback.core.status;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

// ch.qos.logback.core.status.StatusUtil
// public boolean isErrorFree(long threshold)
public class StatusUtil_isErrorFree_10_STest {

    @Test
    public void testIsErrorFree() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Create a status list that contains a single error status
        List<Status> statusList = new ArrayList<>();
        statusList.add(new ErrorStatus("simulated error", null));
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ----- act & assert --------------------------------------------------
        // 1. With a threshold equal to the error level the method should report
        //    that the context is NOT error‑free.
        boolean notErrorFree = StatusUtil.isErrorFree(context, CoreConstants.ERROR_LEVEL);
        assertFalse("Expected isErrorFree to return false when an error status at the threshold exists", notErrorFree);

        // 2. With a threshold higher than the error level the error status should be ignored,
        //    and the method should report that the context IS error‑free.
        boolean errorFree = StatusUtil.isErrorFree(context, CoreConstants.ERROR_LEVEL + 1);
        assertTrue("Expected isErrorFree to return true when threshold exceeds the error level", errorFree);
    }
}
