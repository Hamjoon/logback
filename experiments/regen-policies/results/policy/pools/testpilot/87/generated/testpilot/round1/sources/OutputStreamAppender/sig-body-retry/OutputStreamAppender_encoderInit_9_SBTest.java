package ch.qos.logback.core;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code encoderInit()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_encoderInit_9_SBTest {

    @Test
    public void testEncoderInit() throws Exception {
        /* -------------------------------------------------
         *  1. Normal flow – encoder returns a header, it is
         *     written to the output stream and the appender
         *     stays started.
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        Encoder<Object> goodEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] header = new byte[]{10, 20, 30};
        Mockito.when(goodEncoder.headerBytes()).thenReturn(header);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        TestableAppender appender = new TestableAppender();
        appender.setName("testAppender");
        appender.setEncoder(goodEncoder);
        appender.setOutputStream(baos);
        setStarted(appender, true);               // pretend the appender is already started

        appender.encoderInit();                    // invoke the method under test

        assertArrayEquals("Header bytes must be written to the stream", header, baos.toByteArray());
        assertTrue("Appender must stay started on successful init", isStarted(appender));

        /* -------------------------------------------------
         *  2. Exceptional flow – encoder throws IOException.
         *     The appender must be marked as not started and an
         *     ErrorStatus must be added.
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        Encoder<Object> badEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.when(badEncoder.headerBytes()).thenThrow(new IOException("boom"));

        baos.reset();
        setStarted(appender, true);               // reset to started
        appender.setEncoder(badEncoder);
        appender.clearCapturedStatuses();         // clear any previous status objects

        appender.encoderInit();                    // should handle the exception internally

        assertFalse("Appender must be stopped after encoder failure", isStarted(appender));

        List<Status> captured = appender.getCapturedStatuses();
        assertThat("Exactly one status must be recorded", captured.size(), Matchers.is(1));
        assertThat("Recorded status must be an ErrorStatus", captured.get(0), Matchers.instanceOf(ErrorStatus.class));

        ErrorStatus errorStatus = (ErrorStatus) captured.get(0);
        assertThat("Error message must mention encoder initialization",
                errorStatus.getMessage(), Matchers.containsString("Failed to initialize encoder"));
    }

    /** Helper to set the private {@code started} flag via reflection (searches the class hierarchy). */
    private static void setStarted(OutputStreamAppender<?> appender, boolean value) throws Exception {
        Field f = findField(appender.getClass(), "started");
        f.setAccessible(true);
        f.set(appender, value);
    }

    /** Helper to read the private {@code started} flag via reflection (searches the class hierarchy). */
    private static boolean isStarted(OutputStreamAppender<?> appender) throws Exception {
        Field f = findField(appender.getClass(), "started");
        f.setAccessible(true);
        return (Boolean) f.get(appender);
    }

    /** Walks up the class hierarchy to locate a declared field. */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }

    /** Subclass that captures statuses added by the appender. */
    static class TestableAppender extends OutputStreamAppender<Object> {
        private final List<Status> captured = new ArrayList<>();

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the encoderInit logic.
        }

        @Override
        public void addStatus(Status status) {
            captured.add(status);
            super.addStatus(status);
        }

        List<Status> getCapturedStatuses() {
            return captured;
        }

        void clearCapturedStatuses() {
            captured.clear();
        }
    }
}
