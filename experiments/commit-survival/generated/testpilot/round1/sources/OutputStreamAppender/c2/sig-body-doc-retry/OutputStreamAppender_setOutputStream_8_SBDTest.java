package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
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

    @Test
    public void testSetOutputStream() {
        // -------------------------------------------------
        // 1) When an encoder is present the encoder must be
        //    initialised (started) and the previously set stream must be closed.
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderWithEncoder = new OutputStreamAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the concrete class for testing
            }
        };

        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        appenderWithEncoder.setEncoder(mockEncoder);

        OutputStream firstStream = Mockito.mock(OutputStream.class);
        appenderWithEncoder.setOutputStream(firstStream); // first assignment – no previous stream to close

        OutputStream secondStream = Mockito.mock(OutputStream.class);
        appenderWithEncoder.setOutputStream(secondStream); // should close firstStream and start encoder again

        // verify that the previous stream was closed
        Mockito.verify(firstStream, Mockito.times(1)).close();
        // verify that the encoder's start method was invoked exactly twice (once per setOutputStream call)
        Mockito.verify(mockEncoder, Mockito.times(2)).start();

        // -------------------------------------------------
        // 2) When no encoder is set a warning status must be added.
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderWithoutEncoder = new OutputStreamAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };

        OutputStream stream = Mockito.mock(OutputStream.class);
        appenderWithoutEncoder.setOutputStream(stream);

        List<Status> statusList = appenderWithoutEncoder.getStatusManager().getCopyOfStatusList();

        // there should be at least one status and it must be a WarnStatus containing the expected message
        assertThat(statusList, not(empty()));
        assertThat(statusList, hasItem(allOf(
                instanceOf(WarnStatus.class),
                hasProperty("message", containsString("Encoder has not been set"))
        )));
    }
}
