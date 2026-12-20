package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_subAppend_6_STest {

    @Test
    public void testSubAppend() throws Exception {
        // ----- set up a temporary file for the appender -----
        Path tempPath = Files.createTempFile("rolling-test", ".log");
        tempPath.toFile().deleteOnExit();

        // ----- create the appender and its context -----
        RollingFileAppender<LoggingEvent> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempPath.toString());

        // ----- mock RollingPolicy and TriggeringPolicy -----
        RollingPolicy rollingPolicy = mock(RollingPolicy.class);
        @SuppressWarnings("unchecked")
        TriggeringPolicy<LoggingEvent> triggeringPolicy = (TriggeringPolicy<LoggingEvent>) mock(TriggeringPolicy.class);

        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // ----- start the appender (initialises the policies) -----
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // ----- create a dummy logging event -----
        Logger logger = (Logger) org.slf4j.LoggerFactory.getLogger("testLogger");
        LoggingEvent event = new LoggingEvent(
                Logger.FQCN,
                logger,
                Level.INFO,
                "test message",
                null,
                null);

        // ----- case 1: triggering policy says we must roll over -----
        when(triggeringPolicy.isTriggeringEvent(appender, event)).thenReturn(true);

        appender.subAppend(event);

        // verify that rollover was invoked exactly once
        verify(rollingPolicy, times(1)).rollover();

        // ----- case 2: triggering policy says no roll over -----
        reset(rollingPolicy);
        when(triggeringPolicy.isTriggeringEvent(appender, event)).thenReturn(false);

        appender.subAppend(event);

        // verify that rollover was NOT invoked
        verify(rollingPolicy, never()).rollover();
    }
}
