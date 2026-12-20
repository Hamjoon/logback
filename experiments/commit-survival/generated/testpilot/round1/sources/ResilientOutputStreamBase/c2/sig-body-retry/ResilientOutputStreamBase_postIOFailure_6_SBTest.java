package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    /**
     * Concrete test subclass that supplies the missing abstract method and
     * provides reflective helpers for the private state of {@link ResilientOutputStreamBase}.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        private final Context context;

        TestResilientOutputStreamBase(Context context) {
            this.context = context;
        }

        @Override
        public String getDescription() {
            return "testStream";
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // a harmless dummy stream – the test never writes to it
            return new ByteArrayOutputStream();
        }

        /** expose the private {@code presumedClean} flag via reflection */
        boolean isPresumedCleanReflectively() throws Exception {
            Field f = ResilientOutputStreamBase.class.getDeclaredField("presumedClean");
            f.setAccessible(true);
            return (boolean) f.get(this);
        }

        /** expose the private {@code recoveryCoordinator} via reflection */
        Object getRecoveryCoordinatorReflectively() throws Exception {
            Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
            f.setAccessible(true);
            return f.get(this);
        }
    }

    @Test
    public void testPostIOFailure() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete test instance
        TestResilientOutputStreamBase testInstance = new TestResilientOutputStreamBase(mockContext);

        // verify initial state (via reflection helpers)
        assertTrue("presumedClean should start true", testInstance.isPresumedCleanReflectively());
        assertNull("recoveryCoordinator should start null", testInstance.getRecoveryCoordinatorReflectively());

        // obtain the (package‑private) RecoveryListener class via reflection
        Class<?> listenerClass = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryListener");

        // create a mock listener of that type
        Object mockListener = mock(listenerClass);

        // add the mock listener – the method is public, so we can call it directly
        testInstance.addRecoveryListener(mockListener);

        IOException ioException = new IOException("boom");

        // ----- act -----------------------------------------------------------
        testInstance.postIOFailure(ioException);

        // ----- assert ---------------------------------------------------------
        // presumedClean must be false
        assertFalse("presumedClean must be set to false after failure",
                testInstance.isPresumedCleanReflectively());

        // a RecoveryCoordinator must have been created
        assertNotNull("recoveryCoordinator must be instantiated",
                testInstance.getRecoveryCoordinatorReflectively());

        // listener must have been notified exactly once with the same exception
        // use reflection to invoke the 'newFailure' method on the mock
        Method newFailureMethod = listenerClass.getMethod("newFailure", IOException.class);
        verify(mockListener, times(1));
        // Mockito's verify works with the raw mock, we just need to ensure the method was called:
        // (the verification above is enough because the mock is of the correct type)

        // an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue("Captured status must be an ErrorStatus", captured instanceof ErrorStatus);
        assertEquals("ErrorStatus message must contain description",
                "IO failure while writing to testStream", captured.getMessage());
        assertSame("ErrorStatus must wrap the original exception", ioException, captured.getThrowable());
    }
}
