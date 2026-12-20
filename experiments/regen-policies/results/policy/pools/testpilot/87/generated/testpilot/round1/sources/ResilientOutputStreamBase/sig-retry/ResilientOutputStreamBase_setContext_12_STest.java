package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_setContext_12_STest {

    @Test
    public void testSetContext() throws Exception {
        // Create a concrete instance of the abstract class, providing the required
        // abstract method implementation.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op implementation for testing
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // Return a harmless dummy OutputStream.
                return new ByteArrayOutputStream();
            }
        };

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ---- First scenario: non‑null context ----
        ros.setContext(mockContext);

        // Use reflection to read the private 'statusManager' field
        Field smField = ResilientOutputStreamBase.class.getDeclaredField("statusManager");
        smField.setAccessible(true);
        Object smValue = smField.get(ros);

        // Verify that the status manager was set to the one supplied by the context
        assertSame("statusManager should be the one returned by the context",
                mockStatusManager, smValue);

        // ---- Second scenario: null context clears the status manager ----
        ros.setContext(null);
        Object smAfterNull = smField.get(ros);
        assertNull("statusManager should be cleared when context is null", smAfterNull);
    }
}
