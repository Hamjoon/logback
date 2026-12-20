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

import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class ResilientOutputStreamBase_attemptRecovery_8_SBTest {

    @Test
    public void testAttemptRecovery() throws Exception {
        /* ---------- SUCCESSFUL RECOVERY ---------- */
        // mock context & status manager
        Context mockContextSuccess = Mockito.mock(Context.class);
        StatusManager mockStatusMgrSuccess = Mockito.mock(StatusManager.class);
        Mockito.when(mockContextSuccess.getStatusManager()).thenReturn(mockStatusMgrSuccess);

        // instance that will succeed when opening a new stream
        TestResilientOutputStream successStream = new TestResilientOutputStream(true);
        successStream.setContext(mockContextSuccess);
        // simulate an existing (failed) output stream
        successStream.os = new ByteArrayOutputStream();

        successStream.attemptRecovery();

        // verify that close() was invoked
        assertTrue("close() should have been called", successStream.closed);
        // verify that an InfoStatus was added
        ArgumentCaptor<Status> infoCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusMgrSuccess, Mockito.times(1)).add(infoCaptor.capture());
        Status infoStatus = infoCaptor.getValue();
        assertThat(infoStatus, instanceOf(InfoStatus.class));
        // verify state after successful recovery
        assertTrue("presumedClean must be true after successful recovery", successStream.presumedClean);
        assertNotNull("os must be non‑null after successful recovery", successStream.os);

        /* ---------- FAILED RECOVERY ---------- */
        // mock context & status manager for the failure case
        Context mockContextFail = Mockito.mock(Context.class);
        StatusManager mockStatusMgrFail = Mockito.mock(StatusManager.class);
        Mockito.when(mockContextFail.getStatusManager()).thenReturn(mockStatusMgrFail);

        // instance that will throw IOException when opening a new stream
        TestResilientOutputStream failStream = new TestResilientOutputStream(false);
        failStream.setContext(mockContextFail);
        failStream.os = new ByteArrayOutputStream();

        failStream.attemptRecovery();

        // verify that close() was invoked again
        assertTrue("close() should have been called on failure case", failStream.closed);
        // verify that an ErrorStatus was added
        ArgumentCaptor<Status> errCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusMgrFail, Mockito.times(1)).add(errCaptor.capture());
        Status errStatus = errCaptor.getValue();
        assertThat(errStatus, instanceOf(ErrorStatus.class));
        // verify state after failed recovery
        assertFalse("presumedClean must be false after failed recovery", failStream.presumedClean);
        assertNull("os must be null after failed recovery", failStream.os);
    }

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase}
     * that allows us to control the outcome of {@code openNewOutputStream()}.
     */
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final boolean openSucceeds;
        boolean closed = false;

        TestResilientOutputStream(boolean openSucceeds) {
            this.openSucceeds = openSucceeds;
        }

        @Override
        protected String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            if (openSucceeds) {
                return new ByteArrayOutputStream();
            }
            throw new IOException("simulated open failure");
        }

        @Override
        public void close() throws IOException {   // made public to match the superclass signature
            closed = true;
            if (os != null) {
                os.close();
            }
        }
    }
}
