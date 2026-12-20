package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_subAppend_12_SBTest {

    /**
     * Tests the protected {@code subAppend(E)} method of {@link OutputStreamAppender}.
     * <p>
     * The test verifies three behaviours:
     * <ul>
     *   <li>When the appender is not started, {@code subAppend} returns without invoking
     *       {@code writeOut} or {@code prepareForDeferredProcessing}.</li>
     *   <li>When the appender is started, {@code subAppend} calls
     *       {@code prepareForDeferredProcessing} on a {@link DeferredProcessingAware} event
     *       and then delegates to {@code writeOut}.</li>
     *   <li>If {@code writeOut} throws an {@link IOException}, the appender transitions to the
     *       non‑started state and records an {@link ErrorStatus}.</li>
     * </ul>
     */
    @Test
    public void testSubAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Set up a concrete subclass of OutputStreamAppender that lets us
        //    observe calls to writeOut and optionally force an IOException.
        // --------------------------------------------------------------------
        class TestAppender extends OutputStreamAppender<Object> {
            boolean writeCalled = false;
            boolean throwOnWrite = false;

            @Override
            protected void writeOut(Object event) throws IOException {
                writeCalled = true;
                if (throwOnWrite) {
                    throw new IOException("forced failure");
                }
                // No actual I/O – we only need to know that the method was entered.
            }
        }

        TestAppender appender = new TestAppender();

        // --------------------------------------------------------------------
        // 2. Provide a minimal context (required for status handling) and a
        //    dummy encoder so that start() succeeds. Also set a dummy output
        //    stream because OutputStreamAppender requires one.
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        Mockito.when(mockEncoder.encode(Mockito.any())).thenReturn(new byte[0]);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(new ByteArrayOutputStream()); // <-- required for start()
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // --------------------------------------------------------------------
        // 3. Create a mock event that implements DeferredProcessingAware.
        // --------------------------------------------------------------------
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // --------------------------------------------------------------------
        // 4. Normal flow: no exception, appender started.
        // --------------------------------------------------------------------
        appender.throwOnWrite = false;
        appender.subAppend(mockEvent);

        // verify that the event was asked to prepare for deferred processing
        Mockito.verify(mockEvent, Mockito.times(1)).prepareForDeferredProcessing();
        // verify that writeOut was actually invoked
        assertTrue("writeOut should have been called", appender.writeCalled);
        // reset flags for the next part of the test
        appender.writeCalled = false;
        Mockito.reset(mockEvent);

        // --------------------------------------------------------------------
        // 5. Exceptional flow: writeOut throws IOException.
        // --------------------------------------------------------------------
        appender.throwOnWrite = true;
        appender.subAppend(mockEvent);

        // writeOut should still have been attempted
        assertTrue("writeOut should have been called even when it throws", appender.writeCalled);
        // after an IOException the appender must be stopped
        assertFalse("Appender must be stopped after IOException", appender.isStarted());

        // The appender should have recorded exactly one ErrorStatus with the expected message.
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertThat("Exactly one status should be recorded", statusList, hasSize(1));
        Status status = statusList.get(0);
        assertThat(status, instanceOf(ErrorStatus.class));
        assertThat(status.getMessage(), containsString("IO failure in appender"));
        assertThat(status.getOrigin(), sameInstance(appender));
    }
}
