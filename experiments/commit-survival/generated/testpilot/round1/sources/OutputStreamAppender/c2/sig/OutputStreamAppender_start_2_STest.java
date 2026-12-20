package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Tests for {@link OutputStreamAppender#start()}.
 */
public class OutputStreamAppender_start_2_STest {

    @Test
    public void testStart() {
        // ---------- successful start ----------
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setName("SUCCESS");
        // mock encoder
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);
        // real output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // invoke start
        appender.start();

        // appender should be started and encoder.start() invoked
        assertTrue("Appender should be started when encoder and output stream are set", appender.isStarted());
        Mockito.verify(encoder, Mockito.times(1)).start();

        // no error status should be present
        List<Status> successStatuses = appender.getStatusManager().getCopyOfStatusList();
        assertThat("No error status expected on successful start", successStatuses,
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class))));

        // ---------- failure start (missing encoder) ----------
        OutputStreamAppender<DeferredProcessingAware> badAppender = new OutputStreamAppender<>();
        badAppender.setName("MISSING_ENCODER");
        // only set output stream, leave encoder null
        ByteArrayOutputStream badBaos = new ByteArrayOutputStream();
        badAppender.setOutputStream(badBaos);

        // invoke start
        badAppender.start();

        // appender must not be started
        assertFalse("Appender should NOT be started when encoder is missing", badAppender.isStarted());

        // an ErrorStatus about missing encoder should be recorded
        List<Status> errorStatuses = badAppender.getStatusManager().getCopyOfStatusList();
        boolean foundEncoderError = errorStatuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("No encoder set"));
        assertTrue("ErrorStatus about missing encoder should be present", foundEncoderError);
    }
}
