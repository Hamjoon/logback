package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_setContext_12_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract ResilientOutputStreamBase
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op
            }

            @Override
            public void flush() {
                // no‑op
            }

            @Override
            public void close() {
                // no‑op
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Return a harmless dummy stream – the test does not use it.
                return new ByteArrayOutputStream();
            }
        };

        // Act: set the context
        ros.setContext(mockContext);

        // Assert: the private 'context' field is set to the mock
        Field contextField = ResilientOutputStreamBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(ros);
        assertSame("Context field should be set to the provided mock", mockContext, actualContext);

        // Assert: the private 'statusManager' field is set to the mock's status manager
        Field smField = ResilientOutputStreamBase.class.getDeclaredField("statusManager");
        smField.setAccessible(true);
        Object actualStatusManager = smField.get(ros);
        assertSame("StatusManager field should be set to the context's status manager",
                mockStatusManager, actualStatusManager);

        // Verify that the context's getStatusManager() was invoked exactly once
        verify(mockContext, times(1)).getStatusManager();
        verifyNoMoreInteractions(mockContext);
    }
}
