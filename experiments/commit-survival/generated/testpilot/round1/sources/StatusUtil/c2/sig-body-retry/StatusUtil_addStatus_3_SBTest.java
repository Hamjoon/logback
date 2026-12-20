package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addStatus_3_SBTest {

    @Test
    public void testAddStatus() {
        // ----- scenario 1 : StatusManager is present -----
        // mock the collaborators
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        Status mockStatus = mock(Status.class);

        // make the context return the mocked manager
        when(mockContext.getStatusManager()).thenReturn(mockManager);

        // create the util with the mocked context (constructor injects the manager)
        StatusUtil util = new StatusUtil(mockContext);

        // invoke the method under test
        util.addStatus(mockStatus);

        // verify that the manager's add method was called exactly once with the same status
        verify(mockManager, times(1)).add(mockStatus);

        // ----- scenario 2 : StatusManager is null (no context set) -----
        // a new util without a context – its internal manager (sm) stays null
        // we pass null to the Context‑based constructor to simulate the absence of a context
        StatusUtil utilWithoutContext = new StatusUtil((Context) null);

        // calling addStatus should be a no‑op and must not throw any exception
        try {
            utilWithoutContext.addStatus(mockStatus);
        } catch (Exception e) {
            fail("addStatus should not throw when StatusManager is null, but got: " + e);
        }

        // No further interaction with the previously created mockManager beyond the first call
        verifyNoMoreInteractions(mockManager);
    }
}
