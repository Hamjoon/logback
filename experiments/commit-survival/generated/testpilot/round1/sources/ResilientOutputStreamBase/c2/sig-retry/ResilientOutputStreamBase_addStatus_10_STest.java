package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#addStatus(Status)}.
 */
public class ResilientOutputStreamBase_addStatus_10_STest {

    @Test
    public void testAddStatus() {
        // ----- Scenario 1: context is present -----
        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract class
        ResilientOutputStreamBase rosWithContext = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // No‑op implementation for the abstract method
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // Return a harmless dummy stream for the test
                return new ByteArrayOutputStream();
            }
        };
        // Inject the mocked context
        rosWithContext.setContext(mockContext);

        // Create a status object to add
        Status infoStatus = new InfoStatus("test info status", rosWithContext);

        // Invoke the method under test
        rosWithContext.addStatus(infoStatus);

        // Verify that the status was forwarded to the StatusManager exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(infoStatus);

        // ----- Scenario 2: context is null -----
        // Create another instance without setting a context
        ResilientOutputStreamBase rosWithoutContext = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // No‑op implementation for the abstract method
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // Return a harmless dummy stream for the test
                return new ByteArrayOutputStream();
            }
        };

        // The call must not throw any exception even though the context is null
        try {
            rosWithoutContext.addStatus(infoStatus);
        } catch (Exception e) {
            fail("addStatus should not throw when the context is null, but got: " + e);
        }
        // No further verification is needed – the absence of an exception proves the contract.
    }
}
