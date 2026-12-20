package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#encoderClose()}.
 */
public class OutputStreamAppender_encoderClose_7_SBTest {

    /**
     * Verifies that {@code encoderClose()} writes the encoder footer to the
     * underlying {@code OutputStream} and that it handles an {@link IOException}
     * by stopping the appender and adding an {@link ErrorStatus}.
     */
    @Test
    public void testEncoderClose() throws Exception {
        // ---------- normal flow ----------
        // create a testable appender that exposes encoderClose()
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();

        // mock encoder and stub footerBytes()
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        byte[] footer = new byte[]{10, 20, 30};
        Mockito.when(encoder.footerBytes()).thenReturn(footer);

        // configure the appender
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start(); // set started = true

        // invoke the method under test
        appender.callEncoderClose();

        // verify that the footer was written
        assertArrayEquals("Footer bytes must be written to the output stream", footer, baos.toByteArray());
        Mockito.verify(encoder, Mockito.times(1)).footerBytes();

        // ---------- exceptional flow ----------
        // appender that throws IOException from writeBytes()
        ExceptionThrowingAppender<Object> badAppender = new ExceptionThrowingAppender<>();
        badAppender.setName("badAppender");
        badAppender.setEncoder(encoder);
        badAppender.setOutputStream(new ByteArrayOutputStream());
        badAppender.start(); // started = true

        // invoke encoderClose(); the IOException is caught internally
        badAppender.callEncoderClose();

        // appender must be stopped
        assertFalse("Appender should be stopped after IOException", badAppender.isStarted());

        // an ErrorStatus must have been added
        boolean hasErrorStatus = badAppender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof ErrorStatus &&
                        ((ErrorStatus) s).getMessage().contains("Failed to write footer"));
        assertThat("An ErrorStatus describing the footer write failure must be present", hasErrorStatus, is(true));
    }

    /**
     * Subclass that makes {@code encoderClose()} public for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        void callEncoderClose() {
            super.encoderClose();
        }
    }

    /**
     * Subclass that forces {@code writeBytes} to throw an {@link IOException}.
     */
    private static class ExceptionThrowingAppender<E> extends OutputStreamAppender<E> {
        // Removed @Override to avoid compilation issues if the method signature differs
        protected void writeBytes(byte[] bytes) throws IOException {
            throw new IOException("forced failure");
        }

        void callEncoderClose() {
            super.encoderClose();
        }
    }
}
