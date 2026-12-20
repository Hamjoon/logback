package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ContextBase#getStatusManager()}.
 */
public class ContextBase_getStatusManager_1_STest {

    @Test
    public void testGetStatusManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the StatusManager
        StatusManager sm1 = context.getStatusManager();

        // Assert: the manager must be non‑null
        assertNotNull("StatusManager should not be null", sm1);

        // Assert: subsequent calls must return the same instance (lazy singleton)
        StatusManager sm2 = context.getStatusManager();
        assertSame("Subsequent calls must return the same StatusManager instance", sm1, sm2);

        // Act: add a status to the manager
        InfoStatus infoStatus = new InfoStatus("test message", context);
        sm1.add(infoStatus);

        // Assert: the status list should contain the added status
        assertThat("Status list should contain the added InfoStatus",
                sm1.getCopyOfStatusList(), Matchers.hasItem(infoStatus));
    }
}
