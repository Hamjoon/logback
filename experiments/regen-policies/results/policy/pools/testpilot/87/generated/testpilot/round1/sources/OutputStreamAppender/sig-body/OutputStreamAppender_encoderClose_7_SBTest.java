package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#encoderClose()}.
 */
public class OutputStreamAppender_encoderClose_7_SBTest {

    /**
     * Verifies that {@code encoderClose()} writes the encoder footer when both
     * {@code encoder} and {@code outputStream} are present, and that it handles
     * an {@link IOException} by stopping the appender and adding an {@link ErrorStatus}.
     */
    @Test
    public void testEncoderClose() throws Exception {
        // ---------- normal flow ----------
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        byte[] footer = "FOOTER".getBytes(StandardCharsets.UTF_8);
        Mockito.when(encoder.footerBytes()).thenReturn(footer);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        appender.start();               // sets started = true
        appender.encoderClose();

        assertArrayEquals("Footer should be written to the output stream", footer, baos.toByteArray());

        // ---------- exceptional flow ----------
        Encoder<Object> badEncoder = Mockito.mock(Encoder.class);
        byte[] badFooter = "BAD".getBytes(StandardCharsets.UTF_8);
        Mockito.when(badEncoder.footerBytes()).thenReturn(badFooter);

        OutputStream failingOs = Mockito.mock(OutputStream.class);
        // make write(byte[]) throw IOException
        Mockito.doThrow(new IOException("simulated write failure"))
               .when(failingOs).write(Mockito.any(byte[].class));

        TestableOutputStreamAppender failingAppender = new TestableOutputStreamAppender();
        failingAppender.setEncoder(badEncoder);
        failingAppender.setOutputStream(failingOs);
        failingAppender.start();
        failingAppender.encoderClose();

        // after IOException the appender must be stopped
        assertFalse("Appender should be stopped after write failure", failingAppender.isStarted());

        // an ErrorStatus with the expected message must have been added
        List<ch.qos.logback.core.status.Status> statuses = failingAppender.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus should be present", statuses, hasItem(
                hasProperty("message", containsString("Failed to write footer for appender named"))
        ));
        // ensure the status is of type ErrorStatus
        assertThat("The status should be an ErrorStatus", statuses, hasItem(
                instanceOf(ErrorStatus.class)
        ));
    }

    /**
     * Minimal concrete subclass exposing the protected setters of {@link OutputStreamAppender}.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        void setEncoder(Encoder<Object> enc) {
            this.encoder = enc;
        }

        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }
    }
}
