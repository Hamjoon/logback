package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OutputStreamAppender_encoderInit_9_STest {

    /**
     * Tests {@link OutputStreamAppender#encoderInit()} in two situations:
     * <ul>
     *   <li>When an encoder is set, {@code encoder.init(OutputStream)} must be invoked with the appender's output stream.</li>
     *   <li>When no encoder is set, an {@link ErrorStatus} must be added to the appender's {@link StatusManager}.</li>
     * </ul>
     */
    @Test
    public void testEncoderInit() throws Exception {
        // -----------------------------------------------------------------
        // 1. Encoder present – verify that init() is called with the correct stream
        // -----------------------------------------------------------------
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setName("TEST-APPENDER");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // Use a concrete Encoder implementation so we can inspect the init call
        TestEncoder testEncoder = new TestEncoder();
        appender.setEncoder(testEncoder);

        // invoke the protected method via the public wrapper
        appender.invokeEncoderInit();

        // encoder.init must have been called exactly once with the same OutputStream
        assertSame("Encoder should receive the same OutputStream instance", baos, testEncoder.getInitStream());

        // -----------------------------------------------------------------
        // 2. No encoder – verify that an ErrorStatus is recorded
        // -----------------------------------------------------------------
        appender.setEncoder(null);
        // clear any previously recorded statuses
        appender.getStatusManager().clear();

        appender.invokeEncoderInit();

        List<ch.qos.logback.core.status.Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus should be added when encoder is null", statusList, hasSize(greaterThanOrEqualTo(1)));
        // find the first ErrorStatus
        ErrorStatus errorStatus = null;
        for (ch.qos.logback.core.status.Status s : statusList) {
            if (s instanceof ErrorStatus) {
                errorStatus = (ErrorStatus) s;
                break;
            }
        }
        assertNotNull("ErrorStatus should be present", errorStatus);
        assertThat(errorStatus.getMessage(), containsString("No encoder set"));
        assertThat(errorStatus.getMessage(), containsString("TEST-APPENDER"));
    }

    /**
     * A concrete subclass exposing {@code encoderInit()} for testing.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
        @Override
        protected void append(DeferredProcessingAware eventObject) {
            // No‑op – not needed for this test
        }

        /** Public wrapper that simply forwards to the protected method under test. */
        void invokeEncoderInit() {
            super.encoderInit();
        }
    }

    /**
     * Simple Encoder implementation that records the OutputStream passed to {@code init}.
     */
    private static class TestEncoder extends EncoderBase<DeferredProcessingAware> {
        private OutputStream initStream;

        @Override
        public void init(OutputStream os) {
            this.initStream = os;
        }

        @Override
        public void doEncode(DeferredProcessingAware event) {
            // No‑op – not needed for this test
        }

        OutputStream getInitStream() {
            return initStream;
        }
    }
}
