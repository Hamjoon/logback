package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextBase_getStatusManager_1_STest {

    @Test
    public void testGetStatusManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the StatusManager twice
        StatusManager firstCall = context.getStatusManager();
        StatusManager secondCall = context.getStatusManager();

        // Assert: the manager is never null
        assertNotNull("StatusManager should not be null", firstCall);

        // Assert: both calls return the same instance (singleton per context)
        assertSame("Subsequent calls should return the same StatusManager instance", firstCall, secondCall);

        // Additional behavior check: the manager should accept a status entry
        InfoStatus info = new InfoStatus("test-message", context);
        firstCall.add(info);

        // Verify that the status was recorded
        assertThat("Status list should contain the added InfoStatus",
                firstCall.getCopyOfStatusList(),
                hasItem(info));
    }
}
