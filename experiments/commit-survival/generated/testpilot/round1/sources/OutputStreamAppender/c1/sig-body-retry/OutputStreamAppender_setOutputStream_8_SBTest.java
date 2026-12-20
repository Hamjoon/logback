package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_SBTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>the previously set {@link OutputStream} is closed when a new one is supplied,</li>
     *   <li>the encoder (when present) is initialised (its {@code start()} method is invoked) only once,</li>
     *   <li>the encoder's {@code footerBytes()} method is invoked when the previous stream is closed,</li>
     *   <li>a warning is recorded when the encoder is {@code null}.</li>
     * </ul>
     */
    @Test
    public void testSetOutputStream() throws Exception {
        // -----------------------------------------------------------------
        // 1. Scenario where an encoder is present
        // -----------------------------------------------------------------
        // create a concrete appender (OutputStreamAppender is abstract)
        class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
            @Override
            protected void append(DeferredProcessingAware eventObject) {
                // no‑op for the test
            }
        }

        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());

        // mock encoder and two output streams
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        OutputStream firstStream = Mockito.mock(OutputStream.class);
        OutputStream secondStream = Mockito.mock(OutputStream.class);

        // attach the encoder
        appender.setEncoder(encoder);

        // first call – should initialise the encoder (start + header)
        appender.setOutputStream(firstStream);
        // second call – should close the first stream (footer) and write a new header
        appender.setOutputStream(secondStream);

        // -------------------------------------------------------------
        // Verify interactions with the encoder
        // -------------------------------------------------------------
        // start() should be called exactly once (the first time)
        Mockito.verify(encoder, Mockito.times(1)).start();

        // headerBytes() should be called twice – once for each stream
        Mockito.verify(encoder, Mockito.times(2)).headerBytes();

        // footerBytes() should be called once – when the first stream is closed
        Mockito.verify(encoder, Mockito.times(1)).footerBytes();

        // -------------------------------------------------------------
        // Verify interactions with the output streams
        // -------------------------------------------------------------
        // the first stream must be closed exactly once
        Mockito.verify(firstStream, Mockito.times(1)).close();

        // the second stream must not have been closed yet
        Mockito.verify(secondStream, Mockito.never()).close();

        // confirm that the internal outputStream field now points to secondStream
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        assertSame("outputStream should be the most recently set stream", secondStream, outField.get(appender));

        // -----------------------------------------------------------------
        // 2. Scenario where no encoder is set – a warning should be recorded
        // -----------------------------------------------------------------
        TestAppender appenderNoEncoder = new TestAppender();
        appenderNoEncoder.setContext(new ContextBase());

        OutputStream loneStream = Mockito.mock(OutputStream.class);
        appenderNoEncoder.setOutputStream(loneStream);

        // retrieve statuses recorded by the appender
        StatusManager sm = appenderNoEncoder.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // there must be at least one WARN status containing the expected message
        boolean found = false;
        for (Status s : statusList) {
            if (s.getLevel() == Status.WARN && s.getMessage().contains("Encoder has not been set")) {
                found = true;
                break;
            }
        }
        assertTrue("A WARN status about missing encoder should be recorded", found);
    }
}
