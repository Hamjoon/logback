package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import org.hamcrest.MatcherAssert;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_closeOutputStream_6_STest {

    @Test
    public void testCloseOutputStream() throws Exception {
        // create a testable appender and give it a context (so it has a StatusManager)
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(new ch.qos.logback.core.ContextBase());

        // -------------------------------------------------
        // 1) Normal close – the stream should be closed and no error status added
        // -------------------------------------------------
        OutputStream normalOs = mock(OutputStream.class);
        appender.setOutputStream(normalOs);          // use the public setter from OutputStreamAppender
        appender.callCloseOutputStream();            // invoke the protected method via the test subclass

        // verify that close() was invoked
        verify(normalOs, times(1)).close();

        // there must be no ErrorStatus in the status manager
        assertTrue(appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .noneMatch(s -> s instanceof ErrorStatus));

        // -------------------------------------------------
        // 2) Exceptional close – IOException should be caught and an ErrorStatus recorded
        // -------------------------------------------------
        OutputStream badOs = mock(OutputStream.class);
        IOException ioException = new IOException("boom");
        doThrow(ioException).when(badOs).close();

        // replace the stream and clear any previous statuses
        appender.setOutputStream(badOs);
        appender.getStatusManager().clear();

        appender.callCloseOutputStream();

        // verify that close() was still invoked
        verify(badOs, times(1)).close();

        // an ErrorStatus must now be present
        MatcherAssert.assertThat(
                appender.getStatusManager().getCopyOfStatusList(),
                Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));

        // and its message should contain the expected text
        ErrorStatus errorStatus = (ErrorStatus) appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElse(null);
        assertNotNull(errorStatus);
        MatcherAssert.assertThat(errorStatus.getMessage(),
                Matchers.containsString("Failed to close output stream"));
    }

    /**
     * A thin subclass that only exposes the protected {@code closeOutputStream()}
     * method for testing. The public {@code setOutputStream(OutputStream)} method
     * from {@link OutputStreamAppender} is used directly, so we do not override it.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        /** Expose the protected {@code closeOutputStream()} as a public method for the test. */
        void callCloseOutputStream() {
            super.closeOutputStream();
        }
    }
}
