package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RollingFileAppender_subAppend_6_SBTest {

    /**
     * Verifies that {@code RollingFileAppender#subAppend(Object)}:
     * <ul>
     *   <li>asks the {@link TriggeringPolicy} whether a rollover is required,</li>
     *   <li>invokes {@code rollover()} when the policy returns {@code true},</li>
     *   <li>and finally delegates to the superclass implementation which writes the event
     *       using the configured {@link Encoder}.</li>
     * </ul>
     */
    @Test
    public void testSubAppend() throws Exception {
        // ----- set‑up a temporary file for the appender -----
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // ----- create a concrete appender that records whether rollover() was called -----
        class TestAppender extends RollingFileAppender<Object> {
            private boolean rolloverCalled = false;

            @Override
            public void rollover() {               // must be at least as visible as the original method
                rolloverCalled = true;               // record the call
                // do NOT invoke super.rolling() – we only want to know that it was triggered
            }

            /** expose the protected subAppend for the test */
            void invokeSubAppend(Object event) {
                super.subAppend(event);
            }

            boolean isRolloverCalled() {
                return rolloverCalled;
            }
        }

        TestAppender appender = new TestAppender();

        // ----- configure the appender -----
        ContextBase context = new ContextBase();
        appender.setContext(context);
        appender.setFile(tempFile.getAbsolutePath());

        // mock encoder – returns a known byte array for any event
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        byte[] encoded = "test-message".getBytes("UTF-8");
        Mockito.when(encoder.encode(Mockito.any())).thenReturn(encoded);
        appender.setEncoder(encoder);

        // mock triggering policy – always signals a rollover
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> policy = Mockito.mock(TriggeringPolicy.class);
        // the first argument is the currently active file (File), we accept any File instance
        Mockito.when(policy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
               .thenReturn(true);
        appender.setTriggeringPolicy(policy);

        // start the appender (opens the file, etc.)
        appender.start();

        // ----- fire a dummy event through subAppend -----
        Object dummyEvent = new Object();
        appender.invokeSubAppend(dummyEvent);

        // ----- assertions -----
        // 1. rollover() must have been invoked because the policy returned true
        assertTrue("rollover() should have been called", appender.isRolloverCalled());

        // 2. the encoder must have been used to encode the event
        Mockito.verify(encoder, Mockito.times(1)).encode(dummyEvent);

        // 3. the encoded bytes must have been written to the file
        byte[] fileContent = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File should contain the encoded message", encoded, fileContent);
    }
}
