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

public class ContextBase_isStarted_14_SBTest {

    @Test
    public void testIsStarted() {
        // Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // By default the context should not be started.
        assertFalse("Context should not be started initially", context.isStarted());

        // Starting the context must set the started flag to true.
        context.start();
        assertTrue("Context should be started after start()", context.isStarted());

        // Stopping the context must reset the started flag to false.
        context.stop();
        assertFalse("Context should not be started after stop()", context.isStarted());
    }
}
