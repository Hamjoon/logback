package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#getContext()}.
 */
public class ResilientOutputStreamBase_getContext_11_STest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * required for instantiation in the test.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // For the purpose of this test we simply return a fixed in‑memory stream.
            return delegate;
        }

        @Override
        protected void closeOutputStream() throws IOException {
            delegate.close();
        }
    }

    @Test
    public void testGetContext() {
        // Arrange: create the object under test and a mock Context
        TestResilientOutputStream ros = new TestResilientOutputStream();
        Context mockContext = Mockito.mock(Context.class);

        // Act & Assert: before a context is set, getContext() should return null
        assertNull("Context should be null before it is set", ros.getContext());

        // Act: set the mock context
        ros.setContext(mockContext);

        // Assert: getContext() must now return the same instance that was set
        assertSame("getContext() should return the Context that was set via setContext()", 
                   mockContext, ros.getContext());
    }
}
