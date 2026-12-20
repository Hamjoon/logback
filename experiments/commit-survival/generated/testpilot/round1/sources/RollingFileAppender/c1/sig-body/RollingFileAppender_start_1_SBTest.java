package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingFileAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file to act as the log destination
        File tempLogFile = File.createTempFile("logback-test", ".log");
        tempLogFile.deleteOnExit();

        // Mock TriggeringPolicy – it must be non‑null and already started
        TriggeringPolicy<Object> triggeringPolicy = Mockito.mock(TriggeringPolicy.class);
        Mockito.when(triggeringPolicy.isStarted()).thenReturn(true);

        // Mock RollingPolicy – it must be non‑null and report no compression (prudent mode not used)
        RollingPolicy rollingPolicy = Mockito.mock(RollingPolicy.class);
        Mockito.when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);

        // Create the appender and wire everything together
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(ContextUtil.getContext());
        appender.setName("testAppender");
        appender.setFile(tempLogFile.getAbsolutePath());

        // Force append to false to verify that start() forces it to true
        appender.setAppend(false);

        // Set a simple, non‑colliding file name pattern
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", null);
        appender.setFileNamePattern(fileNamePattern);

        // Attach the mocked policies
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);

        // ----- Act -----------------------------------------------------------
        appender.start();

        // ----- Assert --------------------------------------------------------
        // The appender should be started
        assertTrue("Appender should be started", appender.isStarted());

        // Append mode must have been forced to true
        assertTrue("Append mode must be true after start()", appender.isAppend());

        // The currently active file should be the file we set
        Field activeFileField = FileAppender.class.getDeclaredField("currentlyActiveFile");
        activeFileField.setAccessible(true);
        File activeFile = (File) activeFileField.get(appender);
        assertNotNull("currentlyActiveFile should not be null", activeFile);
        assertEquals("Active file path must match the configured file",
                tempLogFile.getAbsolutePath(), activeFile.getAbsolutePath());

        // Verify that the mocked policies were consulted
        Mockito.verify(triggeringPolicy).isStarted();
        Mockito.verify(rollingPolicy).getCompressionMode();
    }
}
