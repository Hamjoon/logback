package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_subAppend_6_STest {

    /**
     * A minimal {@link DeferredProcessingAware} implementation used only for the purpose
     * of exercising {@link RollingFileAppender#subAppend(Object)}.
     */
    private static class DummyEvent implements DeferredProcessingAware {
        @Override
        public void prepareForDeferredProcessing() {
            // no‑op – nothing to defer in this dummy implementation
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // ----- set up a temporary file for the appender -----
        Path tempPath = Files.createTempFile("rolling-test", ".log");
        tempPath.toFile().deleteOnExit();

        // ----- create the appender and its context -----
        RollingFileAppender<DummyEvent> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempPath.toString());

        // ----- mock RollingPolicy and TriggeringPolicy -----
        RollingPolicy rollingPolicy = mock(RollingPolicy.class);
        @SuppressWarnings("unchecked")
        TriggeringPolicy<DummyEvent> triggeringPolicy = (TriggeringPolicy<DummyEvent>) mock(TriggeringPolicy.class);

        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // ----- start the appender (initialises the policies) -----
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // ----- create a dummy logging event -----
        DummyEvent event = new DummyEvent();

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
