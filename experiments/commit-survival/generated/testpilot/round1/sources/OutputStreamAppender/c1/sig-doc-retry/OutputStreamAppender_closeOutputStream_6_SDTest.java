package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Test for {@link OutputStreamAppender#closeOutputStream()}.
 */
public class OutputStreamAppender_closeOutputStream_6_SDTest {

    /**
     * A concrete subclass that exposes the protected {@code closeOutputStream()} method.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        void invokeClose() {
            super.closeOutputStream();
        }
    }

    @Test
    public void testCloseOutputStream() throws Exception {
        // -------------------------------------------------
        // 1. Normal close – the underlying stream should be closed exactly once.
        // -------------------------------------------------
        ContextBase context1 = new ContextBase();
        TestableOutputStreamAppender appender1 = new TestableOutputStreamAppender();
        appender1.setContext(context1);

        OutputStream mockStream = Mockito.mock(OutputStream.class);
        // inject the mock into the protected field 'outputStream'
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(appender1, mockStream);

        // invoke the method under test
        appender1.invokeClose();

        // verify that close() was called exactly once
        Mockito.verify(mockStream, Mockito.times(1)).close();

        // no error status should have been added
        List<Status> statusList1 = context1.getStatusManager().getCopyOfStatusList();
        assertTrue("No error status expected on successful close", statusList1.isEmpty());

        // -------------------------------------------------
        // 2. Exceptional close – IOException should be turned into an ErrorStatus.
        // -------------------------------------------------
        // use a brand‑new appender instance so we can set a fresh context
        ContextBase context2 = new ContextBase();
        TestableOutputStreamAppender appender2 = new TestableOutputStreamAppender();
        appender2.setContext(context2);

        // create a mock that throws IOException on close()
        OutputStream failingStream = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(failingStream).close();

        // inject the failing mock
        outField.set(appender2, failingStream);

        // invoke again; exception should be caught internally
        appender2.invokeClose();

        // verify close was attempted
        Mockito.verify(failingStream, Mockito.times(1)).close();

        // now a single ErrorStatus with the expected message must be present
        List<Status> statusList2 = context2.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus should be recorded when close throws IOException",
                statusList2,
                Matchers.hasItem(Matchers.<Status>hasProperty("message",
                        Matchers.containsString("Failed to close output stream"))));

        // also ensure the status is of type ErrorStatus
        assertThat("Recorded status should be an ErrorStatus",
                statusList2,
                Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));
    }
}
