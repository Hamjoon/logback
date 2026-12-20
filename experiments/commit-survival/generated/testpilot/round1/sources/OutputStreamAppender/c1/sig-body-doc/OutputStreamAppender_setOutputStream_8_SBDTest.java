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
        //    – the encoder is initialised,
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

        // first call – should initialise the encoder
        appender.setOutputStream(firstStream);
        Mockito.verify(mockEncoder, Mockito.times(1)).init(appender);

        // second call – should close the first stream and initialise the encoder again
        appender.setOutputStream(secondStream);
        Mockito.verify(firstStream, Mockito.times(1)).close();
        Mockito.verify(mockEncoder, Mockito.times(2)).init(appender);

        // ------------------------------------------------------------
        // 2. Verify that a warning is added when no encoder has been set.
        // ------------------------------------------------------------
        TestAppender noEncoderAppender = new TestAppender();
        noEncoderAppender.setContext(context);
        // clear any previous statuses so we can focus on the new warning
        StatusManager sm = context.getStatusManager();
        if (sm instanceof ch.qos.logback.core.status.BasicStatusManager) {
            ((ch.qos.logback.core.status.BasicStatusManager) sm).clear();
        }

        OutputStream someStream = Mockito.mock(OutputStream.class);
        noEncoderAppender.setOutputStream(someStream);

        List<Status> statuses = sm.getCopyOfStatusList();
        // there must be at least one WARN status containing the expected message
        assertThat(statuses, hasItem(allOf(
                hasProperty("level", equalTo(Status.WARN)),
                hasProperty("message", containsString("Encoder has not been set"))
        )));
    }
}
