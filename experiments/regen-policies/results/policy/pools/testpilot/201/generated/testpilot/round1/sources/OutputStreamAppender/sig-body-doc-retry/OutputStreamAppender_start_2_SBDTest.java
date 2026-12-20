package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_start_2_SBDTest {

    /**
     * Verifies that {@link OutputStreamAppender#start()} behaves correctly:
     * <ul>
     *   <li>When both {@code encoder} and {@code outputStream} are supplied the appender starts,
     *       the encoder is initialised (its {@code headerBytes()} method is invoked) and no {@link ErrorStatus} is recorded.</li>
     *   <li>When the {@code encoder} is missing the appender does not start and an
     *       {@link ErrorStatus} is added to the status manager.</li>
     * </ul>
     */
    @Test
    public void testStart() {
        // ---------- successful start ----------
        TestOutputStreamAppender successAppender = new TestOutputStreamAppender();
        successAppender.setName("SUCCESS");
        successAppender.setOutputStream(new ByteArrayOutputStream());

        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        successAppender.setEncoder(mockEncoder);

        successAppender.start();

        // appender should be started
        assertTrue("Appender should be started when encoder and outputStream are set", successAppender.isStarted());

        // encoder.headerBytes() (called via encoderInit) must have been invoked exactly once
        Mockito.verify(mockEncoder, Mockito.times(1)).headerBytes();

        // no ErrorStatus should have been added
        List<Status> statusList = successAppender.getStatusManager().getCopyOfStatusList();
        assertThat("No error status expected on successful start", statusList,
                not(hasItem(instanceOf(ErrorStatus.class))));

        // ---------- failure start (missing encoder) ----------
        TestOutputStreamAppender failAppender = new TestOutputStreamAppender();
        failAppender.setName("FAIL");
        failAppender.setOutputStream(new ByteArrayOutputStream());
        // encoder deliberately NOT set

        failAppender.start();

        // appender must NOT be started
        assertFalse("Appender must not start when encoder is missing", failAppender.isStarted());

        // an ErrorStatus about missing encoder must be present
        List<Status> failStatusList = failAppender.getStatusManager().getCopyOfStatusList();
        boolean hasEncoderError = failStatusList.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("No encoder set"));
        assertTrue("ErrorStatus about missing encoder should be recorded", hasEncoderError);
    }

    /**
     * Minimal concrete subclass of {@link OutputStreamAppender} required for testing.
     */
    private static class TestOutputStreamAppender extends OutputStreamAppender<Object> {
        @Override
        protected void subAppend(Object eventObject) {
            // No‑op: we are only interested in the start() behaviour.
        }
    }
}
