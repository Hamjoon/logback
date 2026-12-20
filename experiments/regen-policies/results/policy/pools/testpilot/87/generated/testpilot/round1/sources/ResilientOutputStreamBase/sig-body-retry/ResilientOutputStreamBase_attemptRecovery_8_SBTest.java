package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_attemptRecovery_8_SBTest {

    @Test
    public void testAttemptRecovery() throws Exception {
        // --------------------------------------------------------------------
        // Common mocks
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // SUCCESS scenario – openNewOutputStream() returns a fresh stream
        // --------------------------------------------------------------------
        OutputStream oldOsSuccess = Mockito.mock(OutputStream.class);
        OutputStream newOsSuccess = Mockito.mock(OutputStream.class);

        TestResilientOutputStream successInstance = new TestResilientOutputStream(
                mockContext, false, newOsSuccess);
        // set the current (failed) stream and state
        successInstance.os = oldOsSuccess;
        successInstance.presumedClean = false;

        // invoke the method under test
        successInstance.attemptRecovery();

        // verify that the old stream was closed
        Mockito.verify(oldOsSuccess).close();

        // verify that an InfoStatus was added (once for this call)
        Mockito.verify(mockStatusManager).add(Mockito.argThat(isInfoStatusWith(
                "Attempting to recover from IO failure on test stream")));

        // verify that no ErrorStatus was added for the successful case
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.argThat(isErrorStatus()));

        // verify state after successful recovery
        assertTrue("presumedClean should be true after successful recovery",
                successInstance.presumedClean);
        assertSame("os should be replaced with the newly opened stream",
                newOsSuccess, successInstance.os);

        // --------------------------------------------------------------------
        // FAILURE scenario – openNewOutputStream() throws IOException
        // --------------------------------------------------------------------
        OutputStream oldOsFail = Mockito.mock(OutputStream.class);

        TestResilientOutputStream failInstance = new TestResilientOutputStream(
                mockContext, true, null);
        failInstance.os = oldOsFail;
        failInstance.presumedClean = false;

        // invoke the method under test again (second call)
        failInstance.attemptRecovery();

        // verify that the old stream was closed again
        Mockito.verify(oldOsFail).close();

        // verify that a second InfoStatus was added
        Mockito.verify(mockStatusManager, Mockito.times(2))
                .add(Mockito.argThat(isInfoStatusWith(
                        "Attempting to recover from IO failure on test stream")));

        // verify that an ErrorStatus was added for the failure
        Mockito.verify(mockStatusManager).add(Mockito.argThat(isErrorStatusWith(
                "Failed to open test stream")));

        // verify state after failed recovery
        assertFalse("presumedClean must stay false after failed recovery",
                failInstance.presumedClean);
        assertNull("os must remain null after failed recovery", failInstance.os);
    }

    // ------------------------------------------------------------------------
    // Helper matchers
    // ------------------------------------------------------------------------
    private static ArgumentMatcher<Status> isInfoStatusWith(String expectedMessage) {
        return status -> status instanceof InfoStatus && status.getMessage().contains(expectedMessage);
    }

    private static ArgumentMatcher<Status> isErrorStatus() {
        return status -> status instanceof ErrorStatus;
    }

    private static ArgumentMatcher<Status> isErrorStatusWith(String expectedMessage) {
        return status -> status instanceof ErrorStatus && status.getMessage().contains(expectedMessage);
    }

    // ------------------------------------------------------------------------
    // Minimal concrete subclass of ResilientOutputStreamBase for testing
    // ------------------------------------------------------------------------
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final boolean failOnOpen;
        private final OutputStream streamToReturn;

        TestResilientOutputStream(Context context, boolean failOnOpen, OutputStream streamToReturn) {
            // ResilientOutputStreamBase implements ContextAware, so we must use the
            // provided setter rather than accessing a (now private) field directly.
            setContext(context);
            this.failOnOpen = failOnOpen;
            this.streamToReturn = streamToReturn;
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            if (failOnOpen) {
                throw new IOException("simulated open failure");
            }
            return streamToReturn;
        }

        @Override
        public String getDescription() {
            return "test stream";
        }
    }
}
