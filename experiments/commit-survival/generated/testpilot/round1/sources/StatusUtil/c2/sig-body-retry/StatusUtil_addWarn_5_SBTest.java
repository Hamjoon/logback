package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_addWarn_5_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock a Context (the Context is not used by addWarn itself,
        // but StatusUtil requires it in its constructor)
        Context mockContext = Mockito.mock(Context.class);
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // a simple caller object – its identity is what we want to verify later
        Object caller = new Object() {
            @Override
            public String toString() {
                return "TestCaller";
            }
        };
        String warningMessage = "Test warning message";

        // Act: invoke the method under test
        statusUtil.addWarn(caller, warningMessage);

        // Assert: a single WarnStatus should have been added with the correct data
        // StatusUtil does not expose the status list directly; we obtain it via its
        // underlying StatusManager.
        List<Status> statusList = statusUtil.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        assertTrue("Recorded status must be a WarnStatus", recordedStatus instanceof WarnStatus);
        assertEquals("Message must match the one supplied to addWarn", warningMessage, recordedStatus.getMessage());
        assertEquals("Caller (origin) must be the same object passed to addWarn", caller, recordedStatus.getOrigin());
    }
}
