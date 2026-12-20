package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.BasicStatusManager
// public int getLevel()
public class BasicStatusManager_getLevel_4_STest {

    @Test
    public void testGetLevel() {
        // Create a new BasicStatusManager instance
        BasicStatusManager statusManager = new BasicStatusManager();

        // Verify the default level (logback defaults to INFO)
        assertEquals("Default level should be INFO", Status.INFO, statusManager.getLevel());

        // Change the level to ERROR and verify
        statusManager.setLevel(Status.ERROR);
        assertEquals("Level should be set to ERROR", Status.ERROR, statusManager.getLevel());

        // Change the level to WARN and verify
        statusManager.setLevel(Status.WARN);
        assertEquals("Level should be set to WARN", Status.WARN, statusManager.getLevel());
    }
}
