package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * required for exercising the protected {@code postIOFailure} method.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        public String getDescription() {
            return "test-output-stream";
        }

        /**
         * The original {@code write} method in {@link ResilientOutputStreamBase}
         * is {@code public}, therefore the override must also be {@code public}.
         */
        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            // No‑op – not used in this test.
        }

        /**
         * In the current Logback version the only abstract method to open a new
         * underlying stream is {@code openNewOutputStream()}.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a harmless in‑memory stream.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testPostIOFailure() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock the Context and its StatusManager.
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the test instance and inject the mocked context.
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ros.setContext(mockContext);

        // Verify the initial state.
        assertTrue("presumedClean should start as true", ros.presumedClean);

        // The recoveryCoordinator field is private – use reflection to read it.
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        assertNull("recoveryCoordinator should be null before first failure", rcField.get(ros));

        // --------------------------------------------------------------------
        // Prepare a mock RecoveryListener and register it.
        // --------------------------------------------------------------------
        // The inner interface is not public, therefore we obtain it via reflection.
        Class<?> listenerClass = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryListener");

        Object mockListener = mock(listenerClass);

        // The list of listeners is protected; we can access it directly.
        // If for some reason it is null, initialise it.
        Field listenersField = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> listeners = (List<Object>) listenersField.get(ros);
        if (listeners == null) {
            listeners = new ArrayList<>();
            listenersField.set(ros, listeners);
        }
        listeners.add(mockListener);

        IOException ioException = new IOException("simulated I/O error");

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        ros.postIOFailure(ioException);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // 1. The status manager must receive an ErrorStatus with the expected message.
        ArgumentCaptor<ErrorStatus> statusCaptor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        ErrorStatus capturedStatus = statusCaptor.getValue();
        assertEquals("IO failure while writing to test-output-stream", capturedStatus.getMessage());
        assertSame("The status should reference the failing instance as origin", ros, capturedStatus.getOrigin());
        assertSame("The original exception must be attached to the status", ioException, capturedStatus.getThrowable());

        // 2. The instance must be marked as not clean.
        assertFalse("presumedClean must be set to false after a failure", ros.presumedClean);

        // 3. A RecoveryCoordinator must have been created.
        Object rc = rcField.get(ros);
        assertNotNull("recoveryCoordinator should be instantiated after the first failure", rc);

        // 4. All registered listeners must be notified of the failure.
        // Verify via Mockito's mocking details because we cannot cast to the
        // non‑public listener type.
        assertEquals("Exactly one invocation should have been made on the listener",
                1, mockingDetails(mockListener).getInvocations().size());
        assertTrue("The invoked method should be newFailure",
                mockingDetails(mockListener).getInvocations().stream()
                        .anyMatch(i -> i.getMethod().getName().equals("newFailure")
                                && i.getArguments().get(0) == ioException));
    }
}
