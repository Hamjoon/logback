package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_setContext_12_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create a mock Context and a minimal concrete instance of the abstract class
        Context mockContext = Mockito.mock(Context.class);

        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Return a harmless in‑memory stream for the test
                return new ByteArrayOutputStream();
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // No‑op – nothing to close in this test implementation
            }
        };

        // Use reflection to access the private 'context' field
        Field ctxField = ResilientOutputStreamBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);

        // Pre‑condition: context should be null
        assertNull("Context should initially be null", ctxField.get(ros));

        // Act: set a non‑null context
        ros.setContext(mockContext);

        // Assert: the internal field now holds the supplied context
        assertSame("Context should be set to the mock instance", mockContext, ctxField.get(ros));

        // Act: set the context back to null
        ros.setContext(null);

        // Assert: the internal field is cleared
        assertNull("Context should be cleared after setting null", ctxField.get(ros));
    }
}
