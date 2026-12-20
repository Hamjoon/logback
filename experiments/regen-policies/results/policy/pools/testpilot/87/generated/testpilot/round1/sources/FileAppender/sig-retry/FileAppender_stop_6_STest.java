package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code stop()} method of {@link FileAppender}.
 *
 * The original test failed because the {@code outputStream} field is declared in the
 * {@link OutputStreamAppender} superclass (as a protected {@code OutputStream}) rather
 * than directly in {@link FileAppender}.  The test now looks up the field in the
 * correct class hierarchy and uses a mock {@link OutputStream} (the concrete type is
 * irrelevant – the {@code close()} method is what we want to verify).
 */
public class FileAppender_stop_6_STest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real FileAppender instance (type parameter is irrelevant)
        // -----------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<>();

        // -----------------------------------------------------------------
        // 2. Mock the OutputStream that the appender will manage
        // -----------------------------------------------------------------
        OutputStream mockStream = mock(OutputStream.class);

        // -----------------------------------------------------------------
        // 3. Inject the mock stream into the private/protected field
        //    The field lives in OutputStreamAppender (the direct superclass)
        // -----------------------------------------------------------------
        Class<?> outputStreamOwner = OutputStreamAppender.class; // superclass that declares the field
        Field outputStreamField = outputStreamOwner.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        outputStreamField.set(appender, mockStream);

        // -----------------------------------------------------------------
        // 4. Force the appender into a "started" state so that stop() does work
        //    The 'started' flag is declared in AppenderBase (the grand‑parent)
        // -----------------------------------------------------------------
        Class<?> startedOwner = AppenderBase.class; // grand‑parent that holds the flag
        Field startedField = startedOwner.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test
        // -----------------------------------------------------------------
        appender.stop();

        // -----------------------------------------------------------------
        // 6. Verify that the mock stream's close() method was called exactly once
        // -----------------------------------------------------------------
        verify(mockStream, times(1)).close();

        // -----------------------------------------------------------------
        // 7. After stop() the appender should report that it is no longer started
        // -----------------------------------------------------------------
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
