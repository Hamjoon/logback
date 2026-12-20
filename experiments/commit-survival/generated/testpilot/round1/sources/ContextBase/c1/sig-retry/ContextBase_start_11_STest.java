package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link ContextBase#start()}.
 */
public class ContextBase_start_11_STest {

    @Test
    public void testStart() {
        // Arrange: create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // Pre‑conditions: the context must not be started and must already have a StatusManager.
        assertFalse("Context should not be started before start() is called", context.isStarted());

        // ContextBase creates a BasicStatusManager in its constructor, so it should be non‑null.
        StatusManager preSm = context.getStatusManager();
        assertNotNull("StatusManager should be instantiated by the constructor", preSm);

        // Act: invoke the method under test.
        context.start();

        // Assert: the context is now started.
        assertTrue("Context should be started after start()", context.isStarted());

        // Assert: the same StatusManager instance is retained.
        StatusManager postSm = context.getStatusManager();
        assertSame("StatusManager instance should be the same after start()", preSm, postSm);

        // Assert: the StatusManager contains an InfoStatus that announces the start.
        boolean foundStartInfo = false;
        for (Status status : postSm.getCopyOfStatusList()) {
            if (status instanceof InfoStatus && status.getMessage().contains("Context started")) {
                foundStartInfo = true;
                break;
            }
        }
        assertTrue("An InfoStatus about context start should be present", foundStartInfo);
    }
}
