package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.layout.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingFileAppender_subAppend_6_SBDTest {

    /**
     * Verifies that {@link RollingFileAppender#subAppend(Object)}:
     * <ul>
     *   <li>asks the {@link TriggeringPolicy} whether a rollover is required,</li>
     *   <li>executes {@code rollover()} when the policy returns {@code true}, and</li>
     *   <li>delegates to the superclass implementation which writes the event to the file.</li>
     * </ul>
     */
    @Test
    public void testSubAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // temporary file that will receive the logged event
        File tempFile = File.createTempFile("rfatest", ".log");
        tempFile.deleteOnExit();

        // a simple event whose toString() will be written to the file
        Object event = new Object() {
            @Override public String toString() {
                return "TEST_EVENT";
            }
        };

        // mock triggering policy that always requests a rollover
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = Mockito.mock(TriggeringPolicy.class);
        Mockito.when(mockPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.eq(event)))
                .thenReturn(true);

        // test appender that records whether rollover() was invoked
        TestRollingFileAppender appender = new TestRollingFileAppender();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setTriggeringPolicy(mockPolicy);

        // Provide a minimal encoder that writes the event's toString() value.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return event.toString();
            }
        };
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(appender.getContext());
        encoder.setLayout(layout);
        encoder.start();
        appender.setEncoder(encoder);

        // RollingFileAppender keeps the currently active file in a protected field.
        // Initialise it via reflection so that the policy receives a non‑null file.
        Field activeFileField = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        activeFileField.setAccessible(true);
        activeFileField.set(appender, tempFile);

        // start the appender (initialises internal structures)
        appender.start();

        // ----- act -----------------------------------------------------------
        appender.callSubAppend(event);

        // ----- assert --------------------------------------------------------
        // 1) rollover() must have been called because the policy returned true
        assertTrue("rollover() should have been invoked", appender.isRolloverCalled());

        // 2) the event must have been written to the file by the superclass implementation
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()));
        assertTrue("file should contain the event's string representation",
                fileContent.contains(event.toString()));
    }

    /**
     * A concrete subclass that exposes the protected {@code subAppend} method
     * and records whether {@code rollover()} was executed.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        private boolean rolloverCalled = false;

        @Override
        public void rollover() {          // <-- must be public to match the superclass
            rolloverCalled = true;
            // we deliberately do NOT perform a real rollover to keep the test simple.
        }

        public void callSubAppend(Object event) {
            super.subAppend(event);
        }

        public boolean isRolloverCalled() {
            return rolloverCalled;
        }
    }
}
