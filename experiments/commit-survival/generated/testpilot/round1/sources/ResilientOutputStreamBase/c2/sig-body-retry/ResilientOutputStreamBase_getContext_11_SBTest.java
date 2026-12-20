package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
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
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op for test
            }

            @Override
            public void write(byte[] b) {
                // no‑op for test
            }

            @Override
            public void write(byte[] b, int off, int len) {
                // no‑op for test
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // Return a harmless in‑memory stream for the test.
                return new ByteArrayOutputStream();
            }
        };

        // 1. Verify the default context is null.
        assertNull("Context should be null before it is set", ros.getContext());

        // 2. Set a mock Context and verify that getContext returns the same instance.
        Context mockContext = Mockito.mock(Context.class);
        ros.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, ros.getContext());
    }
}
