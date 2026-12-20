package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_subAppend_6_SDTest {

    /**
     * A thin wrapper that makes the protected {@code subAppend} method visible for the test.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        void callSubAppend(Object event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file so that the underlying FileAppender can open it
        File tempFile = File.createTempFile("rolling-test", ".log");
        tempFile.deleteOnExit();

        // mock the RollingPolicy and TriggeringPolicy
        RollingPolicy mockRollingPolicy = mock(RollingPolicy.class);
        TriggeringPolicy<Object> mockTriggeringPolicy = mock(TriggeringPolicy.class);

        // make the triggering policy indicate that a rollover is required
        when(mockTriggeringPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
                .thenReturn(true);

        // instantiate the test appender and wire everything together
        TestRollingFileAppender appender = new TestRollingFileAppender();
        // ContextUtil#getContext() is an instance method in this version of Logback
        appender.setContext(new ContextUtil().getContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.start(); // this will also start the mocked policies (no‑ops)

        // ----- act -----------------------------------------------------------
        appender.callSubAppend(new Object()); // invoke the protected subAppend

        // ----- assert --------------------------------------------------------
        // verify that the rolling policy's rollover method was invoked exactly once
        verify(mockRollingPolicy, times(1)).rollover();

        // also verify that the triggering policy was consulted
        verify(mockTriggeringPolicy, times(1))
                .isTriggeringEvent(Mockito.any(File.class), Mockito.any());

        // sanity check – the appender should still be started after the call
        assertThat(appender.isStarted(), is(true));
    }
}
