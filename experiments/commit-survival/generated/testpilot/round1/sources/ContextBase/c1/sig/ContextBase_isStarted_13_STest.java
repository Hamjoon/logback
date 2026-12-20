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

// ch.qos.logback.core.ContextBase
// public boolean isStarted()
public class ContextBase_isStarted_13_STest {

    @Test
    public void testIsStarted() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // By default the context should not be started
        assertFalse("Context should not be started initially", context.isStarted());

        // After invoking start(), isStarted() must return true
        context.start();
        assertTrue("Context should be started after start()", context.isStarted());

        // After invoking stop(), isStarted() must return false again
        context.stop();
        assertFalse("Context should not be started after stop()", context.isStarted());
    }
}
