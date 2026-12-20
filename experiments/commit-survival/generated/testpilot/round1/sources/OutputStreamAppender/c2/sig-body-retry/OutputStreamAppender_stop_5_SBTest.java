package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Tests the {@link OutputStreamAppender#stop()} method.
 */
public class OutputStreamAppender_stop_5_SBTest {

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a concrete appender that returns a controllable OutputStream
        class TestOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
            private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

            @Override
            public java.io.OutputStream getOutputStream() throws IOException {
                return baos;
            }
        }

        TestOutputStreamAppender realAppender = new TestOutputStreamAppender();

        // set a dummy encoder (required for start())
        LayoutWrappingEncoder<DeferredProcessingAware> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new ch.qos.logback.core.LayoutBase<DeferredProcessingAware>() {
            @Override
            public String doLayout(DeferredProcessingAware event) {
                return "";
            }
        });
        encoder.setContext(realAppender.getContext());
        encoder.start();
        realAppender.setEncoder(encoder);

        // spy the appender so we can verify protected method calls
        TestOutputStreamAppender appender = Mockito.spy(realAppender);

        // start the appender – this will initialise the stream and set the started flag
        appender.start();
        assertTrue("pre‑condition: appender must be started", appender.isStarted());

        // ----- act -----------------------------------------------------------
        appender.stop();

        // ----- assert ---------------------------------------------------------
        // 1. the appender must be stopped
        assertFalse("appender should be stopped after stop()", appender.isStarted());

        // 2. closeOutputStream() must have been invoked exactly once
        Mockito.verify(appender, Mockito.times(1)).closeOutputStream();

        // 3. the internal lock must be released (tryLock should succeed)
        Field lockField = OutputStreamAppender.class.getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        ReentrantLock streamWriteLock = (ReentrantLock) lockField.get(appender);
        assertTrue("lock must be released after stop()", streamWriteLock.tryLock());
        // clean up – unlock the lock we just acquired for the assertion
        streamWriteLock.unlock();
    }
}
