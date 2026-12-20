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
        // Create an anonymous concrete subclass of the abstract ResilientOutputStreamBase
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openFile() {
                // no‑op for test
            }

            @Override
            protected void closeFile() {
                // no‑op for test
            }

            @Override
            public void write(int b) {
                // no‑op for test
            }

            @Override
            protected java.io.OutputStream openNewOutputStream() {
                // Return a dummy OutputStream; a ByteArrayOutputStream is sufficient for the test.
                return new java.io.ByteArrayOutputStream();
            }
        };

        // Initially the context should be null
        assertNull("Context should be null before it is set", ros.getContext());

        // Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        ros.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, ros.getContext());
    }
}
