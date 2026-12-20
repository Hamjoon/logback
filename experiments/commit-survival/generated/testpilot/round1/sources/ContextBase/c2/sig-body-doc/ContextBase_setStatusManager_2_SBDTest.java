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
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ContextBase_setStatusManager_2_SBDTest {

    @Test
    public void testSetStatusManager() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Verify that the default StatusManager is non‑null
        assertNotNull("Default StatusManager should not be null", context.getStatusManager());

        // Replace it with a mock StatusManager and verify the replacement
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);
        assertSame("The StatusManager should be replaced by the mock instance",
                mockStatusManager, context.getStatusManager());

        // Attempt to set a null StatusManager and expect IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException e) {
            assertEquals("null StatusManager not allowed", e.getMessage());
        }
    }
}
