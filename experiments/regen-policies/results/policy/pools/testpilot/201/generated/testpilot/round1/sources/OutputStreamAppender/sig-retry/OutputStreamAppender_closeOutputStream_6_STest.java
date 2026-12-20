package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.rolling.LengthCounter;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link OutputStreamAppender#closeOutputStream()}.
 */
public class OutputStreamAppender_closeOutputStream_6_STest {

    /**
     * Verifies that {@code closeOutputStream()} closes the underlying stream,
     * null‑ifies the {@code outputStream} field on a successful close and records an
     * {@link ErrorStatus} when an {@link IOException} is thrown. In the error case the
     * {@code outputStream} field is left untouched (the real Logback implementation
     * does not clear it when closing fails).
     */
    @Test
    public void testCloseOutputStream() throws Exception {
        // --------------------------------------------------------------------
        // Helper subclass that exposes the protected method and captures errors.
        // --------------------------------------------------------------------
        class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
            final List<ErrorStatus> capturedErrors = new ArrayList<>();

            /** expose the protected method */
            void callCloseOutputStream() {
                super.closeOutputStream();
            }

            @Override
            public void addError(String msg, Throwable ex) {
                capturedErrors.add(new ErrorStatus(msg, this, ex));
            }
        }

        // --------------------------------------------------------------------
        // Scenario 1 – normal close (no exception)
        // --------------------------------------------------------------------
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        TestableOutputStreamAppender appender1 = new TestableOutputStreamAppender();
        appender1.setOutputStream(normalOut);

        appender1.callCloseOutputStream();

        // the stream must have been closed
        Mockito.verify(normalOut).close();

        // the internal outputStream field must be null
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        assertNull("outputStream should be null after successful close", outField.get(appender1));

        // no error should have been recorded
        assertTrue("No errors expected for successful close", appender1.capturedErrors.isEmpty());

        // --------------------------------------------------------------------
        // Scenario 2 – IOException during close
        // --------------------------------------------------------------------
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOut).close();

        TestableOutputStreamAppender appender2 = new TestableOutputStreamAppender();
        appender2.setOutputStream(badOut);

        appender2.callCloseOutputStream();

        // the stream's close() was attempted (exception already configured)
        Mockito.verify(badOut).close();

        // the internal outputStream field is *not* cleared when close fails
        assertSame("outputStream should remain the same after a failed close",
                badOut, outField.get(appender2));

        // an ErrorStatus must have been captured
        assertEquals("Exactly one error should be recorded", 1, appender2.capturedErrors.size());
        ErrorStatus status = appender2.capturedErrors.get(0);
        assertThat(status.getMessage(), Matchers.containsString("Failed to close output stream"));
        assertThat(status.getThrowable(), Matchers.instanceOf(IOException.class));
    }
}
