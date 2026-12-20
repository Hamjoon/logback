package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;
import org.mockito.Mockito;

/**
 * Tests for {@link IncludeAction#close(InputStream)}.
 */
public class IncludeAction_close_2_STest {

    /**
     * A concrete subclass that records calls to {@code addError}.
     */
    private static class TestIncludeAction extends IncludeAction {
        String lastErrorMessage;
        Throwable lastErrorThrowable;

        @Override
        protected void addError(String msg) {
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = null;
        }

        @Override
        protected void addError(String msg, Throwable t) {
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = t;
        }
    }

    @Test
    public void testClose() {
        TestIncludeAction action = new TestIncludeAction();

        // 1. Passing a null InputStream must not trigger an error.
        action.close(null);
        assertNull("No error should be recorded for null InputStream", action.lastErrorMessage);
        assertNull("No throwable should be recorded for null InputStream", action.lastErrorThrowable);

        // 2. An InputStream that throws IOException on close must cause an error to be recorded.
        InputStream faultyStream = Mockito.mock(InputStream.class);
        IOException ioException = new IOException("boom");
        try {
            Mockito.doThrow(ioException).when(faultyStream).close();
        } catch (IOException e) {
            // Mockito's doThrow does not actually throw here; this block is never reached.
        }

        action.close(faultyStream);

        assertEquals("Failed to close input stream", action.lastErrorMessage);
        assertNotNull("Throwable should be recorded when close() throws", action.lastErrorThrowable);
        assertSame("Recorded throwable must be the one thrown by the stream", ioException,
                action.lastErrorThrowable);
    }
}
