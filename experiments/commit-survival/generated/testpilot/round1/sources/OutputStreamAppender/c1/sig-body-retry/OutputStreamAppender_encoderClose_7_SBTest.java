package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_encoderClose_7_SBTest {

    /**
     * Helper that returns the {@code started} field defined in {@link ch.qos.logback.core.AppenderBase}
     * (the superclass of {@link OutputStreamAppender}). The field is private, so we make it
     * accessible via reflection.
     */
    private static Field getStartedField() throws NoSuchFieldException {
        // The field lives in AppenderBase, which is the direct superclass of OutputStreamAppender.
        Class<?> superClass = OutputStreamAppender.class.getSuperclass();
        Field f = superClass.getDeclaredField("started");
        f.setAccessible(true);
        return f;
    }

    @Test
    public void testEncoderClose() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal flow – footer bytes are written to the output stream
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setName("TEST");

        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] footer = new byte[]{10, 20, 30};
        Mockito.when(encoder.footerBytes()).thenReturn(footer);
        appender.setEncoder(encoder);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // make the appender think it has been started
        Field startedField = getStartedField();
        startedField.set(appender, true);

        // invoke the method under test
        appender.encoderClose();

        // the footer must have been written
        assertArrayEquals("Footer bytes should be written to the output stream",
                footer, baos.toByteArray());

        // -----------------------------------------------------------------
        // 2. Exceptional flow – IOException while writing footer
        // -----------------------------------------------------------------
        OutputStream failingOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(failingOut).write(Mockito.any(byte[].class));

        appender.setOutputStream(failingOut);
        // reset started flag to true for the second part
        startedField.set(appender, true);

        // invoke again – this time an IOException is simulated
        appender.encoderClose();

        // the appender must have been stopped
        assertFalse("Appender should be stopped after IOException", appender.isStarted());

        // an ErrorStatus must have been added to the status manager
        List<ch.qos.logback.core.status.Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertThat("At least one status should be present", statusList, not(empty()));
        boolean hasError = statusList.stream()
                .anyMatch(s -> s instanceof ErrorStatus &&
                        s.getMessage().contains("Failed to write footer for appender named [TEST]"));
        assertTrue("ErrorStatus with appropriate message must be present", hasError);
    }
}
