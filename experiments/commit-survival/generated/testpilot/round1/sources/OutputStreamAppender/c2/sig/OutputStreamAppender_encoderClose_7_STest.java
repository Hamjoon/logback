package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.ListStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#encoderClose()}.
 */
public class OutputStreamAppender_encoderClose_7_STest {

    /**
     * Verifies that {@code encoderClose()} invokes {@code Encoder#close()} and,
     * when an {@link IOException} is thrown, registers an {@link ErrorStatus}
     * in the appender's {@link ListStatusManager}.
     */
    @Test
    public void testEncoderClose() throws Exception {
        // --------------------------------------------------------------------
        // Setup a test appender that exposes the protected encoderClose() method.
        // --------------------------------------------------------------------
        class TestAppender extends OutputStreamAppender<Object> {
            void callEncoderClose() {
                super.encoderClose();
            }
        }

        TestAppender appender = new TestAppender();

        // Provide a Context with a ListStatusManager so we can inspect statuses.
        ContextBase context = new ContextBase();
        ListStatusManager statusManager = new ListStatusManager();
        context.setStatusManager(statusManager);
        appender.setContext(context);

        // --------------------------------------------------------------------
        // 1) Normal flow – encoder.close() should be called exactly once.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);

        appender.callEncoderClose();

        Mockito.verify(encoder, Mockito.times(1)).close();
        assertTrue("No error status should be recorded on successful close",
                statusManager.getCopyOfStatusList().isEmpty());

        // --------------------------------------------------------------------
        // 2) Exceptional flow – encoder.close() throws IOException.
        //    An ErrorStatus must be added to the status manager.
        // --------------------------------------------------------------------
        // Reset mock to throw an exception on close()
        Mockito.reset(encoder);
        Mockito.doThrow(new IOException("boom")).when(encoder).close();

        // Clear any previously recorded statuses.
        statusManager.clear();

        appender.callEncoderClose();

        // Verify that close() was attempted.
        Mockito.verify(encoder, Mockito.times(1)).close();

        // Verify that an ErrorStatus was recorded.
        assertThat("An ErrorStatus should be present after IOException",
                statusManager.getCopyOfStatusList(),
                hasItem(isA(ErrorStatus.class)));

        // Further assert that the message contains the expected text.
        Status recorded = statusManager.getCopyOfStatusList().get(0);
        assertThat(recorded.getMessage(), containsString("Failed to close encoder"));
    }
}
