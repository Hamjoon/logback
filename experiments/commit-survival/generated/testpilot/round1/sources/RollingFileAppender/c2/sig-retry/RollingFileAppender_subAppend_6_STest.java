package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link RollingFileAppender#subAppend(Object)}.
 */
public class RollingFileAppender_subAppend_6_STest {

    /**
     * A thin wrapper that makes the protected {@code subAppend} method visible for testing.
     */
    private static class TestableRollingFileAppender extends RollingFileAppender<Object> {
        void publicSubAppend(Object event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // temporary file that will receive the log output
        File tempFile = File.createTempFile("rollingFileAppenderTest", ".log");
        tempFile.deleteOnExit();

        // mock layout that converts any event to a constant string
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Object dummyEvent = new Object();
        Mockito.when(mockLayout.doLayout(dummyEvent)).thenReturn("logged-message\n");

        // mock triggering policy – never triggers a rollover
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);
        Mockito.when(mockTriggeringPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
               .thenReturn(false);

        // mock rolling policy – does nothing (we never actually roll)
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        // the rolling policy may be asked for its active file name; return the same file we use
        Mockito.when(mockRollingPolicy.getActiveFileName()).thenReturn(tempFile.getAbsolutePath());

        // configure the appender
        TestableRollingFileAppender appender = new TestableRollingFileAppender();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);               // start with a clean file
        appender.setLayout(mockLayout);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.start();                         // initialise internal state

        // ----- act -----------------------------------------------------------
        appender.publicSubAppend(dummyEvent);
        appender.stop();                          // ensure streams are flushed/closed

        // ----- assert --------------------------------------------------------
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("logged-message\n", fileContent);
    }
}
