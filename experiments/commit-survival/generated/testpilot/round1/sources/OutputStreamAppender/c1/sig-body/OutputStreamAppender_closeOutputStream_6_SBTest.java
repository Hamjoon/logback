package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code closeOutputStream()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_closeOutputStream_6_SBTest {

    @Test
    public void testCloseOutputStream() throws Exception {
        // -----------------------------------------------------------------
        // Set up a testable appender with a mock encoder and a mock stream.
        // -----------------------------------------------------------------
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        Context ctx = new ContextBase();
        appender.setContext(ctx);               // needed for the StatusManager
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);

        OutputStream goodOs = Mockito.mock(OutputStream.class);
        appender.setOutputStream(goodOs);

        // --------------------------------------------------------------
        // Normal close: encoder.close() and stream.close() should be called,
        // and the internal outputStream field must become null.
        // --------------------------------------------------------------
        appender.callCloseOutputStream();

        Mockito.verify(encoder, Mockito.times(1)).close();
        Mockito.verify(goodOs, Mockito.times(1)).close();

        Field osField = OutputStreamAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        assertNull("outputStream should be cleared after close", osField.get(appender));

        // -----------------------------------------------------------------
        // Exception path: make the stream throw IOException on close.
        // The encoder must still be closed and an ErrorStatus must be added.
        // -----------------------------------------------------------------
        OutputStream badOs = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOs).close();
        appender.setOutputStream(badOs);

        // reset encoder mock to verify a second close call
        Mockito.reset(encoder);
        appender.callCloseOutputStream();

        Mockito.verify(encoder, Mockito.times(1)).close();
        // stream.close() was attempted and threw, verification is implicit via the stub

        // Verify that an ErrorStatus was recorded
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus should be present", statuses, hasItem(instanceOf(ErrorStatus.class)));

        ErrorStatus errorStatus = (ErrorStatus) statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("ErrorStatus should not be null", errorStatus);
        assertThat(errorStatus.getMessage(),
                containsString("Could not close output stream for OutputStreamAppender."));
    }

    /**
     * Simple concrete subclass that exposes the protected {@code closeOutputStream()}
     * method for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        void callCloseOutputStream() {
            super.closeOutputStream();
        }
    }
}
