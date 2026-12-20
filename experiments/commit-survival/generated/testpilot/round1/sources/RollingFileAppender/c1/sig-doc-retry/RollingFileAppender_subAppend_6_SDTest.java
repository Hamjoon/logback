package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;

/**
 * Tests the protected {@code subAppend(E)} method of {@link RollingFileAppender}.
 * The test verifies that when the {@link TriggeringPolicy} signals a rollover,
 * the {@link RollingPolicy} is invoked exactly once.
 */
public class RollingFileAppender_subAppend_6_SDTest {

    /**
     * A thin subclass that makes {@code subAppend} visible for testing.
     */
    private static class TestableRollingFileAppender<E> extends RollingFileAppender<E> {
        void invokeSubAppend(E event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file for the appender to write to
        File tempFile = Files.createTempFile("rolling-test", ".log").toFile();
        tempFile.deleteOnExit();

        // mock the policies
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // make the triggering policy always request a rollover
        Mockito.when(mockTriggeringPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
               .thenReturn(true);

        // instantiate the testable appender
        TestableRollingFileAppender<Object> appender = new TestableRollingFileAppender<>();

        // basic configuration required by FileAppender
        appender.setContext(new ContextUtil().getContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);               // start with a clean file
        appender.setPrudent(false);              // default non‑prudent mode

        // inject the mocked policies
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // start the appender (opens the file, etc.)
        appender.start();

        // a simple event – layout is null, so toString() will be used
        Object event = new Object();

        // ----- act -----------------------------------------------------------
        appender.invokeSubAppend(event);

        // ----- assert ---------------------------------------------------------
        // verify that the triggering policy was consulted
        Mockito.verify(mockTriggeringPolicy, Mockito.times(1))
               .isTriggeringEvent(Mockito.any(File.class), Mockito.eq(event));

        // verify that a rollover was requested exactly once
        Mockito.verify(mockRollingPolicy, Mockito.times(1))
               .rollover();

        // clean up
        appender.stop();
        assertTrue("Temporary log file should exist", tempFile.exists());
    }
}
