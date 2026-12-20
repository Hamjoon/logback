package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_encoderClose_7_STest {

    @Test
    public void testEncoderClose() throws Exception {
        // ----- normal close path -------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(new ContextBase());

        @SuppressWarnings("unchecked")
        EncoderBase<Object> encoder = (EncoderBase<Object>) Mockito.mock(EncoderBase.class);
        // encoder.close() does nothing (default behaviour)
        appender.setEncoder(encoder);

        // invoke the protected method (accessible because test is in same package)
        appender.encoderClose();

        // verify that close() was called exactly once
        Mockito.verify(encoder, Mockito.times(1)).close();

        // ----- exceptional close path -------------------------------------------
        // reset the mock to throw an IOException on close()
        EncoderBase<Object> failingEncoder = (EncoderBase<Object>) Mockito.mock(EncoderBase.class);
        Mockito.doThrow(new IOException("boom")).when(failingEncoder).close();

        // replace the encoder in the same appender instance
        appender.setEncoder(failingEncoder);

        // clear any previously recorded statuses
        appender.getStatusManager().clear();

        // invoke encoderClose again – this time it should catch the exception and
        // add an ErrorStatus to the appender's status manager
        appender.encoderClose();

        // verify that close() was attempted
        Mockito.verify(failingEncoder, Mockito.times(1)).close();

        // retrieve the statuses recorded by the appender
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();

        // there should be exactly one status and it must be an ErrorStatus with the
        // expected message fragment
        assertThat(statuses, hasSize(1));
        Status status = statuses.get(0);
        assertTrue(status instanceof ErrorStatus);
        assertThat(status.getMessage(), containsString("Failed to close encoder"));
        assertThat(status.getThrowable(), instanceOf(IOException.class));
        assertThat(status.getThrowable().getMessage(), is("boom"));
    }
}
