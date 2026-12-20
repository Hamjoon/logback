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

import static org.junit.Assert.*;

public class StatusUtil_isWarningOrErrorFree_11_STest {

    @Test
    public void testIsWarningOrErrorFree() {
        // ---------- scenario 1 : a WARN after the threshold → should be false ----------
        // mock context and status manager
        Context ctx1 = Mockito.mock(Context.class);
        StatusManager sm1 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx1.getStatusManager()).thenReturn(sm1);

        // create a WARN status with a timestamp after the threshold
        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getDate()).thenReturn(2_000L); // after threshold

        // create an INFO status (irrelevant for the check)
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getDate()).thenReturn(1_500L);

        List<Status> list1 = new ArrayList<>();
        list1.add(warnStatus);
        list1.add(infoStatus);
        Mockito.when(sm1.getCopyOfStatusList()).thenReturn(list1);

        StatusUtil util1 = new StatusUtil(ctx1);
        assertFalse("Expected false when a WARN status exists after the threshold", util1.isWarningOrErrorFree(1_000L));

        // ---------- scenario 2 : only INFO after the threshold → should be true ----------
        Context ctx2 = Mockito.mock(Context.class);
        StatusManager sm2 = Mockito.mock(StatusManager.class);
        Mockito.when(ctx2.getStatusManager()).thenReturn(sm2);

        // INFO status after the threshold
        Status infoOnly = Mockito.mock(Status.class);
        Mockito.when(infoOnly.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoOnly.getDate()).thenReturn(2_000L);

        List<Status> list2 = new ArrayList<>();
        list2.add(infoOnly);
        Mockito.when(sm2.getCopyOfStatusList()).thenReturn(list2);

        StatusUtil util2 = new StatusUtil(ctx2);
        assertTrue("Expected true when no WARN/ERROR status exists after the threshold", util2.isWarningOrErrorFree(1_000L));
    }
}
