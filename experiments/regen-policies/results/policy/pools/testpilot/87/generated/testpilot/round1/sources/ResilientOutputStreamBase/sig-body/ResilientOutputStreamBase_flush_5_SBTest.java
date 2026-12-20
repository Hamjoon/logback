package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_flush_5_SBTest {

    /**
     * Tests that {@link ResilientOutputStreamBase#flush()} delegates to the underlying
     * {@code OutputStream} and correctly invokes the success or failure hooks.
     *
     * The test covers two situations in a single method:
     * <ul>
     *   <li>flush succeeds – {@code postSuccessfulWrite()} must be called.</li>
     *   <li>flush throws {@link IOException} – {@code postIOFailure(IOException)} must be called.</li>
     * </ul>
     */
    @Test
    public void testFlush() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete test subclass that records hook invocations
        // --------------------------------------------------------------------
        class TestResilientOutputStream extends ResilientOutputStreamBase {
            boolean successfulWriteCalled = false;
            IOException ioFailureException = null;

            @Override
            protected void postSuccessfulWrite() {
                successfulWriteCalled = true;
            }

            @Override
            protected void postIOFailure(IOException e) {
                ioFailureException = e;
            }

            // ----------------------------------------------------------------
            // Minimal ContextAware implementation – not needed for this test
            // ----------------------------------------------------------------
            private Context context;

            @Override
            public void setContext(Context context) {
                this.context = context;
            }

            @Override
            public Context getContext() {
                return context;
            }

            @Override
            public void addStatus(Status status) {
            }

            @Override
            public void addInfo(String msg) {
            }

            @Override
            public void addInfo(String msg, Throwable ex) {
            }

            @Override
            public void addWarn(String msg) {
            }

            @Override
            public void addWarn(String msg, Throwable ex) {
            }

            @Override
            public void addError(String msg) {
            }

            @Override
            public void addError(String msg, Throwable ex) {
            }

            @Override
            public StatusManager getStatusManager() {
                return null;
            }

            // ----------------------------------------------------------------
            // Abstract method from ResilientOutputStreamBase – not used here
            // ----------------------------------------------------------------
            @Override
            protected OutputStream openFile() throws IOException {
                return null;
            }
        }

        TestResilientOutputStream ros = new TestResilientOutputStream();

        // --------------------------------------------------------------------
        // Mock the underlying OutputStream and inject it via reflection
        // --------------------------------------------------------------------
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(ros, mockOs);

        // --------------------------------------------------------------------
        // 1) Successful flush – verify postSuccessfulWrite() is called
        // --------------------------------------------------------------------
        Mockito.doNothing().when(mockOs).flush();

        ros.flush();

        Mockito.verify(mockOs, Mockito.times(1)).flush();
        assertTrue("postSuccessfulWrite should have been called on successful flush", ros.successfulWriteCalled);
        assertNull("postIOFailure should not have been called on successful flush", ros.ioFailureException);

        // --------------------------------------------------------------------
        // Reset flags for the failure scenario
        // --------------------------------------------------------------------
        ros.successfulWriteCalled = false;
        ros.ioFailureException = null;

        // --------------------------------------------------------------------
        // 2) Flush throws IOException – verify postIOFailure() is called
        // --------------------------------------------------------------------
        IOException ioException = new IOException("simulated failure");
        Mockito.doThrow(ioException).when(mockOs).flush();

        ros.flush();

        // flush should have been called a second time
        Mockito.verify(mockOs, Mockito.times(2)).flush();
        assertFalse("postSuccessfulWrite must NOT be called when flush fails", ros.successfulWriteCalled);
        assertSame("postIOFailure should receive the thrown IOException", ioException, ros.ioFailureException);
    }
}
