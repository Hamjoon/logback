package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addStatus_3_SBTest {

    @Test
    public void testAddStatus() {
        // -------------------------------------------------
        // Scenario 1: StatusManager (sm) is non‑null – it must receive the status
        // -------------------------------------------------
        Context ctxWithSm = Mockito.mock(Context.class);
        StatusManager mockSm = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithSm.getStatusManager()).thenReturn(mockSm);

        StatusUtil utilWithSm = new StatusUtil(ctxWithSm);
        Status mockStatus = Mockito.mock(Status.class);

        // invoke the method under test
        utilWithSm.addStatus(mockStatus);

        // verify that the status was forwarded to the manager
        Mockito.verify(mockSm, Mockito.times(1)).add(mockStatus);

        // -------------------------------------------------
        // Scenario 2: StatusManager (sm) is null – method must be a no‑op and not throw
        // -------------------------------------------------
        Context ctxWithoutSm = Mockito.mock(Context.class);
        Mockito.when(ctxWithoutSm.getStatusManager()).thenReturn(null);

        StatusUtil utilWithoutSm = new StatusUtil(ctxWithoutSm);

        // this call should not throw any exception even though sm is null
        try {
            utilWithoutSm.addStatus(mockStatus);
        } catch (Exception e) {
            fail("addStatus should not throw when StatusManager is null, but threw: " + e);
        }

        // No further interactions with the previously created mock manager
        Mockito.verifyNoMoreInteractions(mockSm);
    }
}
