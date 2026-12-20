package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link OutputStreamAppender#encoderClose()}.
 */
public class OutputStreamAppender_encoderClose_7_SBTest {

    @Test
    public void testEncoderClose() throws Exception {
        // -------------------------------------------------
        // 1) Normal flow – footer bytes are written correctly
        // -------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setName("normal");
        appender.setContext(new ch.qos.logback.core.ContextBase());

        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] footer = new byte[]{9, 8, 7};
        Mockito.when(encoder.footerBytes()).thenReturn(footer);
        appender.setEncoder(encoder);

        // use a real ByteArrayOutputStream so we can inspect the written bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(appender, baos);

        // the appender must be started for encoderClose() to actually write the footer
        appender.start();
        assertTrue("Appender should be started before encoderClose()", appender.isStarted());

        // invoke the method under test
        appender.encoderClose();

        // verify that the footer was written to the stream
        assertArrayEquals("Footer bytes should be written to the output stream", footer, baos.toByteArray());

        // -------------------------------------------------
        // 2) Exceptional flow – IOException while writing footer
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderErr = new OutputStreamAppender<>();
        appenderErr.setName("error");
        appenderErr.setContext(new ch.qos.logback.core.ContextBase());

        @SuppressWarnings("unchecked")
        Encoder<Object> encoderErr = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] footerErr = new byte[]{1, 2, 3};
        Mockito.when(encoderErr.footerBytes()).thenReturn(footerErr);
        appenderErr.setEncoder(encoderErr);

        // mock an OutputStream that throws IOException on write
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom"))
                .when(badOut)
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        outField.set(appenderErr, badOut);

        // make the appender think it has been started
        appenderErr.start();
        assertTrue("Appender should be started before encoderClose()", appenderErr.isStarted());

        // invoke the method under test – this should catch the IOException
        appenderErr.encoderClose();

        // after the exception the appender must be stopped
        assertFalse("Appender should be stopped after a write failure", appenderErr.isStarted());

        // an ErrorStatus must have been added
        List<Status> statusList = appenderErr.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus should be present", statusList,
                Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));

        ErrorStatus errorStatus = (ErrorStatus) statusList.stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElseThrow(() -> new AssertionError("ErrorStatus not found"));
        assertThat("ErrorStatus message should mention footer failure",
                errorStatus.getMessage(), Matchers.containsString("Failed to write footer"));
    }
}
