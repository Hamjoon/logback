package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class FileAppender_writeOut_14_SBTest {

    @Test
    public void testWriteOut() throws Exception {
        // Create a FileAppender instance for a generic Object event type
        FileAppender<Object> appender = new FileAppender<>();

        // Enable prudent mode so that writeOut should delegate to safeWriteOut
        appender.setPrudent(true);

        // Spy on the appender to intercept the protected safeWriteOut call
        @SuppressWarnings("unchecked")
        FileAppender<Object> spyAppender = (FileAppender<Object>) Mockito.spy(appender);

        // Stub safeWriteOut to do nothing (avoid actual file I/O)
        doNothing().when(spyAppender).safeWriteOut(any());

        // Create a dummy event
        Object event = new Object();

        // Invoke the method under test
        spyAppender.writeOut(event);

        // Verify that safeWriteOut was called exactly once with the same event
        verify(spyAppender, times(1)).safeWriteOut(event);
    }
}
