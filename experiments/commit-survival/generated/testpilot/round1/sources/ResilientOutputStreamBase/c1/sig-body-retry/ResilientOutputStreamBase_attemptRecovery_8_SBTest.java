package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class ResilientOutputStreamBase_attemptRecovery_8_SBTest {

    /**
     * A concrete subclass of {@link ResilientOutputStreamBase} that lets us
     * control the behaviour of {@code close()} and {@code openNewOutputStream()}.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        private final boolean closeThrows;
        private final boolean openThrows;
        private final OutputStream newStream;
        private boolean closeInvoked = false;

        TestResilientOutputStreamBase(boolean closeThrows,
                                      boolean openThrows,
                                      OutputStream newStream) {
            this.closeThrows = closeThrows;
            this.openThrows = openThrows;
            this.newStream = newStream;
        }

        @Override
        public void close() throws IOException {          // <-- made public to match the superclass
            closeInvoked = true;
            if (closeThrows) {
                throw new IOException("simulated close failure");
            }
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            if (openThrows) {
                throw new IOException("simulated open failure");
            }
            return newStream;
        }

        @Override
        public String getDescription() {
            return "test stream";
        }

        // expose some internals for assertions
        boolean isCloseInvoked() {
            return closeInvoked;
        }

        OutputStream getCurrentOs() {
            return this.os;
        }

        boolean isPresumedClean() {
            return this.presumedClean;
        }
    }

    @Test
    public void testAttemptRecovery() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful recovery (close throws, open succeeds)
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        OutputStream dummyNewStream = new ByteArrayOutputStream();
        TestResilientOutputStreamBase successInstance =
                new TestResilientOutputStreamBase(true, false, dummyNewStream);
        successInstance.setContext(mockContext);
        // give it a non‑null old stream so that close() is exercised
        successInstance.os = new ByteArrayOutputStream();

        successInstance.attemptRecovery();

        // close() should have been invoked (exception ignored)
        assertTrue("close() should have been invoked", successInstance.isCloseInvoked());

        // an InfoStatus must have been added
        ArgumentCaptor<Status> infoCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(infoCaptor.capture());
        Status infoStatus = infoCaptor.getAllValues().stream()
                .filter(s -> s instanceof InfoStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("InfoStatus should have been added", infoStatus);
        assertThat(infoStatus.getMessage(),
                containsString("Attempting to recover from IO failure on test stream"));

        // the new stream must be installed and presumedClean set to true
        assertSame("new output stream should be installed", dummyNewStream, successInstance.getCurrentOs());
        assertTrue("presumedClean should be true after successful recovery", successInstance.isPresumedClean());

        // --------------------------------------------------------------------
        // 2. Failed recovery (open throws)
        // --------------------------------------------------------------------
        Mockito.reset(mockStatusManager); // clear previous interactions

        TestResilientOutputStreamBase failureInstance =
                new TestResilientOutputStreamBase(false, true, null);
        failureInstance.setContext(mockContext);
        failureInstance.os = new ByteArrayOutputStream(); // existing stream

        failureInstance.attemptRecovery();

        // close() should have been invoked (no exception this time)
        assertTrue("close() should have been invoked", failureInstance.isCloseInvoked());

        // both an InfoStatus and an ErrorStatus must have been added
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(captor.capture());

        boolean hasInfo = captor.getAllValues().stream().anyMatch(s -> s instanceof InfoStatus);
        boolean hasError = captor.getAllValues().stream().anyMatch(s -> s instanceof ErrorStatus);
        assertTrue("InfoStatus should be present", hasInfo);
        assertTrue("ErrorStatus should be present", hasError);

        // the error status must contain the expected message
        Status errorStatus = captor.getAllValues().stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("ErrorStatus should have been added", errorStatus);
        assertThat(errorStatus.getMessage(),
                containsString("Failed to open test stream"));

        // after failure, os should remain null (as openNewOutputStream failed)
        assertNull("output stream should be null after failed recovery", failureInstance.getCurrentOs());
        // presumedClean must stay false
        assertFalse("presumedClean should be false after failed recovery", failureInstance.isPresumedClean());
    }
}
