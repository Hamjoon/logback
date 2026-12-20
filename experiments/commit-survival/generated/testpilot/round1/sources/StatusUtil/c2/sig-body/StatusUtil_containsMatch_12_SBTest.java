package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_12_SBTest {

    @Test
    public void testContainsMatch() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(sm);

        // Create three mock Status objects with different levels, messages and timestamps
        Status s1 = Mockito.mock(Status.class);
        Mockito.when(s1.getLevel()).thenReturn(Status.INFO);
        Mockito.when(s1.getMessage()).thenReturn("Hello world");
        Mockito.when(s1.getTimestamp()).thenReturn(1000L);   // before threshold

        Status s2 = Mockito.mock(Status.class);
        Mockito.when(s2.getLevel()).thenReturn(Status.WARN);
        Mockito.when(s2.getMessage()).thenReturn("Warning: something");
        Mockito.when(s2.getTimestamp()).thenReturn(2000L);   // after threshold

        Status s3 = Mockito.mock(Status.class);
        Mockito.when(s3.getLevel()).thenReturn(Status.INFO);
        Mockito.when(s3.getMessage()).thenReturn("Test123");
        Mockito.when(s3.getTimestamp()).thenReturn(3000L);   // after threshold

        // Assemble the list that the StatusManager will return
        List<Status> statusList = new ArrayList<>();
        statusList.add(s1);
        statusList.add(s2);
        statusList.add(s3);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(context);

        // ----- act & assert ---------------------------------------------------
        // 1. Positive case: INFO level, regex matches "Test123" (status s3)
        assertTrue("Expected a matching INFO status with message starting with 'Test'",
                statusUtil.containsMatch(1500L, Status.INFO, "^Test.*"));

        // 2. Negative case: WARN level, regex does not match any WARN message after threshold
        assertFalse("Did not expect a matching WARN status with message starting with 'Hello'",
                statusUtil.containsMatch(1500L, Status.WARN, "^Hello.*"));
    }
}
