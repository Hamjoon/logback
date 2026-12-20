package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingFileAppender_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a real RollingFileAppender instance
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Set a simple context (required for status handling)
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // -----------------------------------------------------------------
        // Mock TriggeringPolicy – must be non‑null and already started
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);
        Mockito.when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // -----------------------------------------------------------------
        // Mock RollingPolicy – must be non‑null, compression mode NONE
        // -----------------------------------------------------------------
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        Mockito.when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setRollingPolicy(mockRollingPolicy);

        // -----------------------------------------------------------------
        // Configure the appender with a file and append = false
        // -----------------------------------------------------------------
        appender.setFile("target/rollingFileAppender_start_1_test.log");
        appender.setAppend(false); // this should be forced to true by start()

        // -----------------------------------------------------------------
        // Invoke start()
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Verify that the appender started successfully
        // -----------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        // -----------------------------------------------------------------
        // Verify that append mode has been forced to true
        // -----------------------------------------------------------------
        assertTrue("Append mode must be true after start()", appender.isAppend());

        // -----------------------------------------------------------------
        // Verify that a warning about mandatory append mode was recorded
        // -----------------------------------------------------------------
        StatusManager sm = appender.getStatusManager();
        assertNotNull("StatusManager must be present", sm);
        boolean foundAppendWarning = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("Append mode is mandatory for RollingFileAppender"));
        assertTrue("A warning about mandatory append mode should be logged", foundAppendWarning);
    }
}
