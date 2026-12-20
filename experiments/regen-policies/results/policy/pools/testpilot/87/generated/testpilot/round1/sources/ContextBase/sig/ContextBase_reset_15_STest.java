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
 * Test for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_15_STest {

    @Test
    public void testReset() {
        // Arrange: create a context and populate it with state
        ContextBase ctx = new ContextBase();

        // put an object into the context
        String key = "testKey";
        String value = "testValue";
        ctx.putObject(key, value);
        assertEquals("Object should be stored before reset", value, ctx.getObject(key));

        // add a status to the status manager
        ctx.getStatusManager().add(new InfoStatus("initial status", ctx));
        assertFalse("Status manager should contain a status before reset",
                ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // add a configuration event listener
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        ctx.addListener(listener);

        // Act: reset the context
        ctx.reset();

        // Assert: the object map is cleared
        assertNull("Object map should be cleared after reset", ctx.getObject(key));

        // Assert: the status manager is cleared
        assertTrue("Status manager should be empty after reset",
                ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // Assert: listeners are removed – fire an event and verify listener is not invoked
        ConfigurationEvent resetEvent = new ConfigurationEvent(this, ConfigurationEvent.ON_RESET);
        ctx.fireConfigurationEvent(resetEvent);
        Mockito.verify(listener, Mockito.never()).onConfigurationEvent(Mockito.any());
    }
}
