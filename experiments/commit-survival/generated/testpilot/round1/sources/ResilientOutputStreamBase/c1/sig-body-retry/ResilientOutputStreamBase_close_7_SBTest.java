package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.StatusListener;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_close_7_SBTest {

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that provides
     * no‑op implementations for all abstract methods. This allows us to instantiate
     * the class and test the behaviour of {@code close()} without pulling in any
     * of Logback's file handling logic.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {

        /* ---------- ResilientOutputStreamBase abstract methods ---------- */

        @Override
        protected void openFile() throws IOException {
            // No‑op – we never actually open a file in this test.
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // No‑op – not used in the test, but must be provided.
            return null;
        }

        /* ------------------- ContextAware interface ------------------- */

        @Override
        public void setContext(Context context) { }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        @Override
        public void addStatusListener(StatusListener listener) { }

        @Override
        public void removeStatusListener(StatusListener listener) { }

        @Override
        public void setStatusManager(StatusManager statusManager) { }

        @Override
        public StatusManager getStatusManager() { return null; }
    }

    @Test
    public void testClose() throws Exception {
        // Create a mock OutputStream
        OutputStream mockOs = mock(OutputStream.class);

        // Instantiate the concrete subclass
        DummyResilientOutputStream ros = new DummyResilientOutputStream();

        // Inject the mock OutputStream into the protected 'os' field via reflection
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(ros, mockOs);

        // Invoke close() – should delegate to mockOs.close()
        ros.close();

        // Verify that close() was called exactly once on the mock
        verify(mockOs, times(1)).close();

        // Now set the internal os to null and ensure close() does not throw
        osField.set(ros, null);
        // Should not throw any exception
        ros.close();
    }
}
