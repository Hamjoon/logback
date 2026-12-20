package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests the {@link OutputStreamAppender#stop()} method.
 */
public class OutputStreamAppender_stop_5_SBTest {

    /**
     * Verifies that {@code stop()} closes the output stream, releases the lock,
     * and marks the appender as stopped.
     */
    @Test
    public void testStop() throws IOException {
        // ----- arrange -------------------------------------------------------
        // a concrete appender that returns a controllable OutputStream
        class TestOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
            private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

            @Override
            protected java.io.OutputStream getOutputStream() throws IOException {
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
        ReentrantLock lock = (ReentrantLock) // access the lock via reflection because it is protected
                java.lang.reflect.Field.class
                        .cast(appender.getClass().getSuperclass().getDeclaredField("streamWriteLock"))
                        .get(appender);
        // make the field accessible
        java.lang.reflect.Field lockField = appender.getClass().getSuperclass()
                .getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        ReentrantLock streamWriteLock = (ReentrantLock) lockField.get(appender);
        assertTrue("lock must be released after stop()", streamWriteLock.tryLock());
        // clean up – unlock the lock we just acquired for the assertion
        streamWriteLock.unlock();
    }
}
