package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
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

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_SBTest {

    @Test
    public void testSetStatusManager() {
        // Arrange
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Act: set a non‑null StatusManager
        context.setStatusManager(mockStatusManager);

        // Assert: the same instance is returned by getStatusManager()
        assertSame("The StatusManager set should be returned by getStatusManager()", 
                   mockStatusManager, context.getStatusManager());

        // Act & Assert: setting a null StatusManager must throw IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when passing null StatusManager");
        } catch (IllegalArgumentException e) {
            assertEquals("null StatusManager not allowed", e.getMessage());
        }
    }
}
