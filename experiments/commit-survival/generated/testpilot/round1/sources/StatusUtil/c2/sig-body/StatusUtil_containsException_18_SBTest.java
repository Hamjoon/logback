package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_containsException_18_SBTest {

    @Test
    public void testContainsException() {
        // Mock a StatusManager
        StatusManager sm = mock(StatusManager.class);

        // Create a throwable hierarchy: IllegalArgumentException caused by NullPointerException
        IllegalArgumentException iae = new IllegalArgumentException("bad argument supplied");
        NullPointerException npe = new NullPointerException("null pointer");
        iae.initCause(npe);

        // Mock a Status that returns the above throwable
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(iae);

        // The StatusManager should return a list containing the mocked Status
        List<Status> statusList = Arrays.asList(status);
        when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil util = new StatusUtil(sm);

        // 1. Exact exception type, no regex -> should be true
        assertTrue(util.containsException(IllegalArgumentException.class, null));

        // 2. Exact exception type with matching regex -> should be true
        assertTrue(util.containsException(IllegalArgumentException.class, "bad.*supplied"));

        // 3. Exact exception type with non‑matching regex -> should be false
        assertFalse(util.containsException(IllegalArgumentException.class, "good.*"));

        // 4. Different exception type (present as cause) -> should be true because the method walks the cause chain
        assertTrue(util.containsException(NullPointerException.class, null));

        // 5. Different exception type not present -> should be false
        assertFalse(util.containsException(RuntimeException.class, null));
    }
}
