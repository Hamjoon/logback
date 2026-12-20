package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_close_7_STest {

    /**
     * Tests {@link ResilientOutputStreamBase#close()} in two situations:
     * <ul>
     *   <li>the underlying {@link OutputStream} closes without error – no {@link ErrorStatus}
     *       should be reported;</li>
     *   <li>the underlying {@link OutputStream} throws an {@link IOException} – an
     *       {@link ErrorStatus} containing that exception must be added to the
     *       {@link StatusManager}.</li>
     * </ul>
     */
    @Test
    public void testClose() throws Exception {
        // --------------------------------------------------------------------
        // Common mocks
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // 1) Successful close – no error status should be added
        // --------------------------------------------------------------------
        OutputStream successOs = Mockito.mock(OutputStream.class);
        TestResilientOutputStream successRos = new TestResilientOutputStream(mockContext, successOs);
        successRos.openFile();               // initialise the protected outputStream field
        successRos.close();                  // invoke the method under test

        // underlying stream must have been closed exactly once
        Mockito.verify(successOs, Mockito.times(1)).close();
        // no ErrorStatus must have been reported
        Mockito.verify(mockStatusManager, Mockito.never())
                .addStatus(Mockito.argThat(s -> s instanceof ErrorStatus));

        // the protected isClosed flag must be true after close()
        Field closedField = ResilientOutputStreamBase.class.getDeclaredField("isClosed");
        closedField.setAccessible(true);
        assertTrue((Boolean) closedField.get(successRos));

        // --------------------------------------------------------------------
        // 2) IOException on close – an ErrorStatus must be reported
        // --------------------------------------------------------------------
        OutputStream failingOs = Mockito.mock(OutputStream.class);
        IOException ioException = new IOException("boom");
        Mockito.doThrow(ioException).when(failingOs).close();

        TestResilientOutputStream failingRos = new TestResilientOutputStream(mockContext, failingOs);
        failingRos.openFile();
        failingRos.close();                  // close() should swallow the IOException

        // underlying stream must have been asked to close
        Mockito.verify(failingOs, Mockito.times(1)).close();

        // capture the status added to the manager and verify it is an ErrorStatus
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).addStatus(statusCaptor.capture());

        boolean errorStatusFound = statusCaptor.getAllValues().stream()
                .anyMatch(s -> s instanceof ErrorStatus && ((ErrorStatus) s).getThrowable() == ioException);
        assertTrue("An ErrorStatus containing the thrown IOException should be added", errorStatusFound);

        // the isClosed flag must also be true in the failure case
        assertTrue((Boolean) closedField.get(failingRos));
    }

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that allows us
     * to inject a mock {@link OutputStream}. The abstract {@code openFile()} and
     * {@code closeFile()} methods are implemented to work with the injected stream.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream delegate;

        TestResilientOutputStream(Context context, OutputStream delegate) {
            setContext(context);
            this.delegate = delegate;
        }

        @Override
        protected void openFile() throws IOException {
            // Directly assign the mock stream to the protected field used by the base class.
            this.outputStream = delegate;
        }

        @Override
        protected void closeFile() throws IOException {
            // Delegate the close operation to the injected mock.
            if (delegate != null) {
                delegate.close();
            }
        }
    }
}
