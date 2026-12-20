package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_SBDTest {

    /**
     * A minimal concrete implementation of {@link OutputStreamAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the setOutputStream behaviour.
        }
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify normal behaviour when an encoder is present:
        //    – the encoder is started,
        //    – a previously set stream is closed,
        //    – the new stream is stored.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        TestAppender appender = new TestAppender();
        appender.setContext(context);

        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        OutputStream firstStream = Mockito.mock(OutputStream.class);
        OutputStream secondStream = Mockito.mock(OutputStream.class);

        // first call – should start the encoder
        appender.setOutputStream(firstStream);
        Mockito.verify(mockEncoder, Mockito.times(1)).start();

        // second call – should close the first stream and start the encoder again
        appender.setOutputStream(secondStream);
        Mockito.verify(firstStream, Mockito.times(1)).close();
        Mockito.verify(mockEncoder, Mockito.times(2)).start();

        // ------------------------------------------------------------
        // 2. Verify that an error status is added when no encoder has been set.
        // ------------------------------------------------------------
        TestAppender noEncoderAppender = new TestAppender();
        noEncoderAppender.setContext(context); // a fresh context gives a fresh StatusManager
        OutputStream someStream = Mockito.mock(OutputStream.class);
        noEncoderAppender.setOutputStream(someStream);

        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();

        // there must be at least one ERROR status containing the expected message
        assertThat(statuses, hasItem(allOf(
                hasProperty("level", equalTo(Status.ERROR)),
                hasProperty("message", containsString("Encoder not set"))
        )));
    }
}
