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
            protected void closeFile() throws IOException {
                // no‑op for test
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                // no‑op for test
            }
        };

        // Act & Assert: before setting, the context should be null
        assertNull("Context should be null before it is set", ros.getContext());

        // Set the mock context
        ros.setContext(mockContext);

        // Verify that getContext returns exactly the instance we set
        assertSame("getContext should return the Context that was set", mockContext, ros.getContext());
    }
}
