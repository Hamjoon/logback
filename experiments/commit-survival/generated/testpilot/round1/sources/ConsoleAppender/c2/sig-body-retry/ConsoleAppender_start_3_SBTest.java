package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests the {@link ConsoleAppender#start()} method.
 */
public class ConsoleAppender_start_3_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a deterministic OutputStream that the mocked ConsoleTarget will return
        ByteArrayOutputStream targetStream = new ByteArrayOutputStream();

        // mock ConsoleTarget so that getStream() returns our known stream
        ConsoleTarget mockTarget = Mockito.mock(ConsoleTarget.class);
        Mockito.when(mockTarget.getStream()).thenReturn(targetStream);

        // spy the appender so we can intercept protected calls
        ConsoleAppender appender = Mockito.spy(new ConsoleAppender());

        // inject the mocked target into the appender (field is private)
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(appender, mockTarget);

        // ensure the Jansi flag is false so the wrapper code is not exercised
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);
        withJansiField.setBoolean(appender, false);

        // capture the OutputStream passed to setOutputStream(...)
        AtomicReference<OutputStream> capturedStream = new AtomicReference<>();
        Mockito.doAnswer(invocation -> {
            OutputStream os = invocation.getArgument(0);
            capturedStream.set(os);
            // invoke the real method so the internal outputStream field gets set
            invocation.callRealMethod();
            return null;
        }).when(appender).setOutputStream(Mockito.any(OutputStream.class));

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // the stream set on the appender must be exactly the one supplied by the target
        assertThat("ConsoleAppender should use the target's stream", capturedStream.get(),
                sameInstance(targetStream));

        // after start() the appender must be marked as started (super.start() was invoked)
        assertTrue("ConsoleAppender should be started after start()", appender.isStarted());
    }
}
