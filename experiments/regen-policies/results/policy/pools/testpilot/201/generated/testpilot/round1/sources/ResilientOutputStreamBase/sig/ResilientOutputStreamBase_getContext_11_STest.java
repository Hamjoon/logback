package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ResilientOutputStreamBase_getContext_11_STest {

    @Test
    public void testGetContext() {
        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Provide a minimal concrete implementation of the abstract class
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
            protected void write(byte[] b, int off, int len) {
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
