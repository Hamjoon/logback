package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

 /**
 * Tests for {@link OutputStreamAppender#encoderInit()}.
 */
public class OutputStreamAppender_encoderInit_9_STest {

    // Concrete subclass so we can instantiate the abstract OutputStreamAppender
    private static class TestAppender extends OutputStreamAppender<Object> {
        @Override
        public OutputStream getOutputStream() {
            // a harmless stream – the test never writes to it
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testEncoderInit() throws Exception {
        // ----- scenario 1: encoder is present -----
        // mock the required collaborators
        Context mockContext = mock(Context.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);

        // create the appender and wire it up
        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);
        appender.setEncoder(mockEncoder);

        // invoke the protected encoderInit() via reflection
        Method encoderInit = OutputStreamAppender.class.getDeclaredMethod("encoderInit");
        encoderInit.setAccessible(true);
        encoderInit.invoke(appender);

        // verify that the encoder received the context and was started
        verify(mockEncoder, times(1)).setContext(mockContext);
        verify(mockEncoder, times(1)).start();

        // ----- scenario 2: encoder is null -----
        // reset the mock to ensure no further interactions are recorded
        reset(mockEncoder);
        appender.setEncoder(null);

        // invoking encoderInit() when encoder is null must be a no‑op and must not throw
        encoderInit.invoke(appender);

        // ensure that no interaction with the (now detached) mock occurred
        verifyNoInteractions(mockEncoder);
    }
}
