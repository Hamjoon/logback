package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class OutputStreamAppender_encoderClose_7_STest {

    @Test
    public void testEncoderClose() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal flow – encoder.close() should be invoked exactly once.
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        @SuppressWarnings("unchecked")
        Encoder<Object> goodEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(goodEncoder);

        // encoderClose() is protected – invoke it via reflection.
        Method encoderCloseMethod = OutputStreamAppender.class.getDeclaredMethod("encoderClose");
        encoderCloseMethod.setAccessible(true);
        encoderCloseMethod.invoke(appender);

        // verify that close() was called on the encoder
        Mockito.verify(goodEncoder, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // 2. Exceptional flow – encoder.close() throws IOException.
        //    The appender must add an ErrorStatus to its StatusManager.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> badEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.doThrow(new IOException("boom")).when(badEncoder).close();

        // Mock a Context and its StatusManager so we can capture the error status.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        appender.setContext(mockContext);
        appender.setEncoder(badEncoder);

        // invoke encoderClose() again – this time it will throw.
        encoderCloseMethod.invoke(appender);

        // Capture the status that was added to the manager.
        ArgumentCaptor<Object> statusCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Object capturedStatus = statusCaptor.getValue();
        assertTrue("Expected an ErrorStatus to be added", capturedStatus instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertTrue("ErrorStatus should wrap an IOException",
                errorStatus.getThrowable() instanceof IOException);
        assertTrue("ErrorStatus message should mention encoder close failure",
                errorStatus.getMessage().contains("Failed to close encoder"));
    }
}
