package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsException_18_SBTest {

    @Test
    public void testContainsException() {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // build a throwable chain: IllegalArgumentException <- RuntimeException <- IllegalStateException
        IllegalArgumentException leaf = new IllegalArgumentException("leaf message");
        RuntimeException middle = new RuntimeException("middle message", leaf);
        IllegalStateException top = new IllegalStateException("top message", middle);

        // create a Status that carries the top throwable
        ErrorStatus errorStatus = new ErrorStatus("some error", this, top);

        // StatusManager should return a list containing the above status
        List<Status> statusList = new ArrayList<>();
        statusList.add(errorStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // instantiate the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act & assert ---------------------------------------------------
        // 1. exact match on leaf exception type and message (regex)
        assertTrue("Should find IllegalArgumentException with matching message",
                statusUtil.containsException(IllegalArgumentException.class, "leaf message"));

        // 2. match on middle exception type, regex ignored (null regex)
        assertTrue("Should find RuntimeException when regex is null",
                statusUtil.containsException(RuntimeException.class, null));

        // 3. match on top exception type with a regex that matches part of the message
        assertTrue("Should find IllegalStateException with regex on message",
                statusUtil.containsException(IllegalStateException.class, "top.*"));

        // 4. negative case: exception type not present
        assertFalse("Should not find NullPointerException",
                statusUtil.containsException(NullPointerException.class, ".*"));

        // 5. negative case: exception type present but message does not match regex
        assertFalse("Should not match IllegalArgumentException with non‑matching regex",
                statusUtil.containsException(IllegalArgumentException.class, "no‑match"));
    }
}
