package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class BasicStatusManager_clear_3_SBTest {

    @Test
    public void testClear() {
        // Arrange – create a manager and populate it with a few statuses
        BasicStatusManager manager = new BasicStatusManager();

        Status status1 = new ErrorStatus("first error", this);
        Status status2 = new WarnStatus("a warning", this);
        manager.add(status1);
        manager.add(status2);

        // Pre‑condition checks: the manager should contain the two statuses
        assertEquals("count before clear", 2, manager.getCount());
        assertEquals("status list size before clear", 2, manager.getCopyOfStatusList().size());

        // Act – clear the manager
        manager.clear();

        // Assert – everything should be reset
        assertEquals("count after clear", 0, manager.getCount());
        assertTrue("status list should be empty after clear", manager.getCopyOfStatusList().isEmpty());
    }
}
