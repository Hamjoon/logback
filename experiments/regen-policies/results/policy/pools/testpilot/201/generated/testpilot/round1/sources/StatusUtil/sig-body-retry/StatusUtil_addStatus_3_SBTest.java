package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StatusUtil_addStatus_3_SBTest {

    @Test
    public void testAddStatus() {
        // ----- Scenario 1: StatusManager is present -----
        // Create mocks for StatusManager and Status
        StatusManager mockManager = mock(StatusManager.class);
        Status mockStatus = mock(Status.class);

        // Initialise StatusUtil with the mocked manager
        StatusUtil util = new StatusUtil(mockManager);

        // Invoke the method under test
        util.addStatus(mockStatus);

        // Verify that the manager's add method was called exactly once with the given status
        verify(mockManager, times(1)).add(mockStatus);

        // ----- Scenario 2: StatusManager is null -----
        // Create a StatusUtil with a null manager (no‑op branch)
        StatusUtil utilWithoutManager = new StatusUtil((StatusManager) null);

        // The call should be a no‑op and must not throw any exception
        try {
            utilWithoutManager.addStatus(mockStatus);
        } catch (Exception e) {
            fail("addStatus should not throw when StatusManager is null, but threw: " + e);
        }

        // No further interactions should have occurred with the mock manager
        verifyNoMoreInteractions(mockManager);
    }
}
