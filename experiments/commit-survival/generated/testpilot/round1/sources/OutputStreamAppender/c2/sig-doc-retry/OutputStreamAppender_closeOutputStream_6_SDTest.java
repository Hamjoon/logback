package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the protected {@code closeOutputStream()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_closeOutputStream_6_SDTest {

    /**
     * A concrete subclass that makes {@code closeOutputStream()} visible for testing.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        void callCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    @Test
    public void testCloseOutputStream() throws Exception {
        // ---------- Scenario 1: normal close (no exception) ----------
        ContextBase ctx1 = new ContextBase();
        TestableOutputStreamAppender appender1 = new TestableOutputStreamAppender();
        appender1.setContext(ctx1);

        // use a real stream that can be closed without error
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        setOutputStream(appender1, baos);

        // invoke the protected method
        appender1.callCloseOutputStream();

        // no error status should have been added
        List<Status> statusList1 = ctx1.getStatusManager().getCopyOfStatusList();
        assertThat("No status should be recorded for successful close", statusList1, is(empty()));

        // ---------- Scenario 2: IOException on close ----------
        ContextBase ctx2 = new ContextBase();
        TestableOutputStreamAppender appender2 = new TestableOutputStreamAppender();
        appender2.setContext(ctx2);

        // mock an OutputStream that throws IOException on close()
        OutputStream failingStream = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(failingStream).close();

        setOutputStream(appender2, failingStream);

        // invoke the protected method – it should catch the exception and log an ErrorStatus
        appender2.callCloseOutputStream();

        List<Status> statusList2 = ctx2.getStatusManager().getCopyOfStatusList();
        assertThat("An error status must be recorded when close() throws", statusList2, hasSize(1));
        Status status = statusList2.get(0);
        assertThat(status, instanceOf(ErrorStatus.class));
        // Adjusted to match the actual message produced by OutputStreamAppender
        assertThat(status.getMessage(), containsString("Could not close output stream"));
        assertThat(status.getThrowable(), instanceOf(IOException.class));
    }

    /**
     * Utility that uses reflection to set the protected {@code outputStream} field of
     * {@link OutputStreamAppender}.
     */
    private static void setOutputStream(OutputStreamAppender<?> appender, OutputStream os) throws Exception {
        Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
        f.setAccessible(true);
        f.set(appender, os);
    }
}
