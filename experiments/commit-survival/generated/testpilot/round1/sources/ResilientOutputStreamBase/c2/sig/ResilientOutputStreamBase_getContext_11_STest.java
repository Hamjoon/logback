package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;

/**
 * Tests for {@link ResilientOutputStreamBase#getContext()}.
 */
public class ResilientOutputStreamBase_getContext_11_STest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context and a concrete instance of the abstract class
        Context mockContext = Mockito.mock(Context.class);

        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openFile() throws IOException {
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
            public void write(byte[] b) {
                // no‑op for test
            }

            @Override
            public void write(byte[] b, int off, int len) {
                // no‑op for test
            }
        };

        // Act: set the context and retrieve it
        ros.setContext(mockContext);
        Context retrieved = ros.getContext();

        // Assert: the retrieved context is the same instance that was set
        assertSame("ResilientOutputStreamBase should return the Context that was set via setContext()", 
                   mockContext, retrieved);
    }
}
