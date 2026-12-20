package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#addStatus(Status)}.
 */
public class StatusUtil_addStatus_3_SBTest {

    @Test
    public void testAddStatus() {
        // -----------------------------------------------------------------
        // 1. Verify that calling addStatus when the internal StatusManager is
        //    null does not throw an exception.
        // -----------------------------------------------------------------
        StatusUtil util = new StatusUtil();               // sm == null by default
        Status dummyStatus = Mockito.mock(Status.class);
        // Should be a no‑op, not a NullPointerException
        util.addStatus(dummyStatus);

        // -----------------------------------------------------------------
        // 2. Verify that when a StatusManager is present, the status is
        //    delegated to it.
        // -----------------------------------------------------------------
        // Mock a Context that returns a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockSM = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);

        // Inject the mock context (this sets the internal sm field)
        util.setContext(mockContext);

        // Create a test status and add it
        Status testStatus = Mockito.mock(Status.class);
        util.addStatus(testStatus);

        // Verify delegation
        Mockito.verify(mockSM, Mockito.times(1)).add(testStatus);
    }
}
