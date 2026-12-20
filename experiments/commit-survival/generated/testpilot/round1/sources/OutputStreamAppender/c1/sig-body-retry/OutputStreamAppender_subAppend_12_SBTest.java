package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OutputStreamAppender_subAppend_12_SBTest {

    // Simple event that implements DeferredProcessingAware
    static class MyEvent implements DeferredProcessingAware {
        boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    // A concrete appender that uses a real Encoder (mocked) and a real OutputStream
    static class TestAppender extends OutputStreamAppender<MyEvent> {
        @Override
        protected void writeOut(MyEvent event) throws IOException {
            // delegate to the encoder as the real implementation does
            Encoder<MyEvent> enc = getEncoder();
            if (enc != null) {
                byte[] bytes = enc.encode(event);
                OutputStream os = getOutputStream();
                if (bytes != null && os != null) {
                    os.write(bytes);
                }
            }
        }
    }

    // An appender that deliberately throws IOException from writeOut
    static class FailingAppender extends OutputStreamAppender<MyEvent> {
        @Override
        protected void writeOut(MyEvent event) throws IOException {
            throw new IOException("boom");
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Not‑started appender must ignore the event
        // --------------------------------------------------------------------
        TestAppender notStarted = new TestAppender();
        Encoder<MyEvent> encoder = Mockito.mock(Encoder.class);
        Mockito.when(encoder.encode(Mockito.any())).thenReturn("msg".getBytes());
        notStarted.setEncoder(encoder);
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        notStarted.setOutputStream(baos1);
        // do NOT call start()
        MyEvent ev1 = new MyEvent();
        notStarted.subAppend(ev1);
        assertEquals("No data should be written when appender is not started", 0, baos1.size());
        assertFalse("Deferred processing should not be triggered when not started", ev1.prepared);

        // --------------------------------------------------------------------
        // 2. Started appender writes data and prepares deferred processing
        // --------------------------------------------------------------------
        TestAppender started = new TestAppender();
        started.setEncoder(encoder);
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        started.setOutputStream(baos2);
        started.start(); // puts the appender into started state
        MyEvent ev2 = new MyEvent();
        started.subAppend(ev2);
        assertEquals("Encoder output must be written", "msg", baos2.toString("UTF-8"));
        assertTrue("Deferred processing must be prepared", ev2.prepared);
        assertTrue("Appender must still be started", started.isStarted());

        // --------------------------------------------------------------------
        // 3. IOException during writeOut puts appender into non‑started state
        //    and registers an ErrorStatus
        // --------------------------------------------------------------------
        FailingAppender failing = new FailingAppender();
        // give the appender a proper Context so that a StatusManager is available
        Context ctx = new ContextBase();
        failing.setContext(ctx);
        failing.setEncoder(encoder);
        failing.setOutputStream(Mockito.mock(OutputStream.class));
        failing.start();
        MyEvent ev3 = new MyEvent();
        failing.subAppend(ev3);
        assertFalse("Appender should be stopped after IOException", failing.isStarted());
        // Verify that an ErrorStatus with the expected message was added
        assertThat("A single ErrorStatus must be present",
                failing.getStatusManager().getCopyOfStatusList(),
                hasItem(allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("IO failure in appender"))
                )));
    }
}
