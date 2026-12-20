package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ResilientOutputStreamBase#getContext()}.
 */
public class ResilientOutputStreamBase_getContext_11_SBTest {

    @Test
    public void testGetContext() {
        // Create a minimal concrete instance of the abstract class.
        // Only the abstract methods required by ResilientOutputStreamBase are
        // implemented; everything else is left as a no‑op.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openNewOutputStream() {
                // no‑op – we do not actually open any stream in this test
            }

            @Override
            public void write(int b) {
                // no‑op – the test does not exercise writing
            }
        };

        // 1. By default the context should be null
        assertNull("Context should be null before it is set", ros.getContext());

        // 2. After setting a mock Context, getContext must return the same instance
        Context mockContext = Mockito.mock(Context.class);
        ros.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, ros.getContext());
    }
}
