package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link IncludeAction#close(InputStream)}.
 */
public class IncludeAction_close_2_STest {

    @Test
    public void testClose() throws Exception {
        // Create a spy so we can verify protected addError calls.
        IncludeAction action = Mockito.spy(new IncludeAction());

        // 1. Passing a null InputStream must be a no‑op and must not throw.
        action.close(null);

        // 2. Passing an InputStream that throws IOException on close must be caught
        //    and result in a call to addError with the expected message and exception.
        InputStream badStream = Mockito.mock(InputStream.class);
        IOException ioException = new IOException("boom");
        Mockito.doThrow(ioException).when(badStream).close();

        // invoke the method under test
        action.close(badStream);

        // Verify that the error was reported exactly once with the correct message and cause.
        Mockito.verify(action, Mockito.times(1))
                .addError("Failed to close input stream", ioException);
    }
}
