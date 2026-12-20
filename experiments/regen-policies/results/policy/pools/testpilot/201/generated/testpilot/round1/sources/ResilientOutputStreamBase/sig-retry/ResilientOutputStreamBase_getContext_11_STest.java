package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_getContext_11_STest {

    @Test
    public void testGetContext() {
        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Provide a minimal concrete implementation of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openNewOutputStream() throws IOException {
                // no‑op for test
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // no‑op for test
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                // no‑op for test
            }
        };

        // Initially the context should be null
        assertNull("Context should be null before it is set", ros.getContext());

        // Set the mock context
        ros.setContext(mockContext);

        // getContext should now return the exact same instance that was set
        assertSame("getContext should return the Context that was set", mockContext, ros.getContext());

        // Repeated calls must return the same reference
        assertSame("Subsequent calls to getContext must return the same instance", mockContext, ros.getContext());
    }
}
