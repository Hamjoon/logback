package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_encoderInit_9_STest {

    /**
     * Utility to set the private {@code outputStream} field of {@link OutputStreamAppender}
     * via reflection.
     */
    private static void setOutputStream(OutputStreamAppender<?> appender, OutputStream os) {
        try {
            Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
            f.setAccessible(true);
            f.set(appender, os);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set outputStream via reflection", e);
        }
    }

    @Test
    public void testEncoderInit() {
        // ---------- SUCCESS CASE ----------
        // Prepare a real appender with a mock encoder that works correctly
        OutputStreamAppender<Object> successAppender = new OutputStreamAppender<>();
        successAppender.setContext(new ContextBase());

        // set a real output stream (private field – use reflection)
        ByteArrayOutputStream baosSuccess = new ByteArrayOutputStream();
        setOutputStream(successAppender, baosSuccess);

        @SuppressWarnings("unchecked")
        Encoder<Object> goodEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        successAppender.setEncoder(goodEncoder);

        // invoke the method under test
        successAppender.encoderInit();

        // verify that encoder.init was called with the same output stream
        Mockito.verify(goodEncoder, Mockito.times(1)).init(Mockito.eq(baosSuccess));

        // verify that no error status was added to the context
        StatusManager smSuccess = successAppender.getContext().getStatusManager();
        List<Status> statusListSuccess = smSuccess.getCopyOfStatusList();
        assertThat("No error status should be present on success",
                statusListSuccess, not(hasItem(instanceOf(ErrorStatus.class))));

        // ---------- FAILURE CASE ----------
        // Prepare another appender with a mock encoder that throws an exception
        OutputStreamAppender<Object> failureAppender = new OutputStreamAppender<>();
        failureAppender.setContext(new ContextBase());

        ByteArrayOutputStream baosFailure = new ByteArrayOutputStream();
        setOutputStream(failureAppender, baosFailure);

        @SuppressWarnings("unchecked")
        Encoder<Object> badEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // make init throw a RuntimeException
        Mockito.doThrow(new RuntimeException("init failure"))
                .when(badEncoder).init(Mockito.any(OutputStream.class));
        failureAppender.setEncoder(badEncoder);

        // invoke the method under test – should catch the exception and register an ErrorStatus
        failureAppender.encoderInit();

        // verify that encoder.init was still called (exception is thrown from the mock)
        Mockito.verify(badEncoder, Mockito.times(1)).init(Mockito.eq(baosFailure));

        // verify that an ErrorStatus was added to the context's status manager
        StatusManager smFailure = failureAppender.getContext().getStatusManager();
        List<Status> statusListFailure = smFailure.getCopyOfStatusList();
        assertThat("An ErrorStatus should be present after encoder init failure",
                statusListFailure, hasItem(instanceOf(ErrorStatus.class)));

        // optionally, check that the message contains the expected text
        boolean messageMatches = statusListFailure.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Failed to initialize encoder"));
        assertTrue("ErrorStatus message should indicate encoder initialization failure", messageMatches);
    }
}
