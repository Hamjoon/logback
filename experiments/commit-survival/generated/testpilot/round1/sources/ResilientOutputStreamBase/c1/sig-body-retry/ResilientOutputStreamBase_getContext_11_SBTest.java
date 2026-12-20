package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#getContext()}.
 */
public class ResilientOutputStreamBase_getContext_11_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context and a concrete instance of the abstract class
        Context mockContext = Mockito.mock(Context.class);
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // No‑op implementation for the abstract method
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // Return a harmless in‑memory stream for the test
                return new ByteArrayOutputStream();
            }
        };

        // Act & Assert: before a context is set, getContext() should return null
        assertNull("Context should be null before it is set", ros.getContext());

        // Set the mock context
        ros.setContext(mockContext);

        // Verify that getContext() now returns the exact same instance that was set
        assertSame("getContext() should return the Context that was set", mockContext, ros.getContext());

        // Additional sanity check: the returned context is not null
        assertNotNull("Context should not be null after being set", ros.getContext());
    }
}
