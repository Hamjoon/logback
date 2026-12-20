package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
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
        // SUCCESS scenario – openNewOutputStream succeeds
        // --------------------------------------------------------------------
        MyResilientOutputStream success = new MyResilientOutputStream();
        success.setContext(mockContext);
        ByteArrayOutputStream existing = new ByteArrayOutputStream();
        success.os = existing;                     // simulate an already‑opened stream
        ByteArrayOutputStream fresh = new ByteArrayOutputStream();
        success.newOs = fresh;                     // will be returned by openNewOutputStream()
        success.closeThrows = false;
        success.openThrows = false;

        success.attemptRecovery();

        // an InfoStatus must have been added
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(
                s -> s instanceof InfoStatus &&
                     s.getMessage().contains("Attempting to recover from IO failure on test stream")
        ));
        // no ErrorStatus must have been added
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.<Status>argThat(
                s -> s instanceof ErrorStatus
        ));
        // the new stream must be stored and presumedClean set to true
        assertSame(fresh, success.os);
        assertTrue(success.presumedClean);

        // reset interactions for the next scenario
        Mockito.reset(mockStatusManager);

        // --------------------------------------------------------------------
        // FAILURE scenario – openNewOutputStream throws IOException
        // --------------------------------------------------------------------
        MyResilientOutputStream failure = new MyResilientOutputStream();
        failure.setContext(mockContext);
        failure.os = existing;                     // again, an existing stream
        failure.closeThrows = false;
        failure.openThrows = true;                 // force an exception
        failure.openException = new IOException("simulated open failure");

        failure.attemptRecovery();

        // an InfoStatus must still be added
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(
                s -> s instanceof InfoStatus &&
                     s.getMessage().contains("Attempting to recover from IO failure on test stream")
        ));
        // an ErrorStatus must be added describing the failure to open
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(
                s -> s instanceof ErrorStatus &&
                     s.getMessage().contains("Failed to open test stream")
        ));
        // because opening failed, presumedClean must stay false
        assertFalse(failure.presumedClean);
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that lets the test control the behaviour of {@code close()} and
     * {@code openNewOutputStream()}.
     */
    static class MyResilientOutputStream extends ResilientOutputStreamBase {
        // control flags for the test
        boolean closeThrows = false;
        boolean openThrows = false;
        IOException openException = null;
        OutputStream newOs = null;

        @Override
        public void close() throws IOException {
            if (closeThrows) {
                throw new IOException("simulated close failure");
            }
            // otherwise do nothing – the test does not need real closing logic
        }

        @Override
        protected String getDescription() {
            return "test stream";
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            if (openThrows) {
                if (openException != null) {
                    throw openException;
                }
                throw new IOException("simulated open failure");
            }
            return newOs;
        }
    }
}
