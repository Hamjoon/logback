package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RollingFileAppender_start_1_SBTest {

    @Test
    public void testStart() {
        // ----- Arrange -------------------------------------------------------
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Minimal context required for status handling
        ContextBase context = new ContextBase();
        appender.setContext(context);
        appender.setName("testAppender");

        // Set a file (required by FileAppender) and deliberately disable append
        appender.setFile("target/test.log");
        appender.setAppend(false); // should be forced to true with a warning

        // Mock a started TriggeringPolicy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTrigger = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);
        Mockito.when(mockTrigger.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(mockTrigger);

        // Mock a RollingPolicy with no compression (required for prudent mode check)
        RollingPolicy mockRolling = Mockito.mock(RollingPolicy.class);
        Mockito.when(mockRolling.getCompressionMode()).thenReturn(CompressionMode.NONE);
        // The RollingFileAppender will ask the rolling policy for the active file name
        // if its own file name is null. We therefore return a non‑null value to avoid NPE.
        Mockito.when(mockRolling.getActiveFileName()).thenReturn("target/test.log");
        appender.setRollingPolicy(mockRolling);

        // ----- Act -----------------------------------------------------------
        appender.start();

        // ----- Assert --------------------------------------------------------
        // The appender should be started
        assertTrue("Appender should be started", appender.isStarted());

        // Append flag must have been switched to true and a warning emitted
        assertTrue("Append flag must be true after start()", appender.isAppend());

        // Verify that a warning about mandatory append mode was added to the status manager
        StatusManager sm = context.getStatusManager();
        assertNotNull("StatusManager must be present", sm);
        boolean hasAppendWarning = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Append mode is mandatory"));
        assertTrue("A warning about mandatory append mode should be present", hasAppendWarning);

        // Verify that the currently active file was set (indirectly via info message)
        boolean hasActiveFileInfo = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("Active log file name"));
        assertTrue("Info about active log file should be present", hasActiveFileInfo);
    }
}
