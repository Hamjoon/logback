package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_STest {

    // Minimal concrete implementation so we can instantiate the abstract class.
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        // ResilientOutputStreamBase requires a concrete implementation of this method.
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a simple in‑memory stream – the actual content is irrelevant for this test.
            return new ByteArrayOutputStream();
        }

        // The signatures of write(int) and flush() in ResilientOutputStreamBase do NOT
        // declare IOException, so the overrides must match exactly.
        @Override
        public void write(int b) {
            // no‑op – we are not testing actual writing behaviour here.
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }

        @Override
        public void flush() {
            // no‑op
        }
    }

    @Test
    public void testAddRecoveryListener() throws Exception {
        // ----- set up a mock Context/StatusManager to capture error status -----
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- create the object under test -----
        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext);

        // ----- 1) add a non‑null listener and verify it is stored -----
        RecoveryListener mockListener = Mockito.mock(RecoveryListener.class);
        ros.addRecoveryListener(mockListener);

        // use reflection to read the private list of listeners
        Field listenersField = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> listeners = (List<RecoveryListener>) listenersField.get(ros);
        assertTrue("Listener should have been added to the internal list", listeners.contains(mockListener));

        // ----- 2) add a null listener and verify an ErrorStatus is reported -----
        ros.addRecoveryListener(null);

        // verify that an ErrorStatus with the expected message was added to the StatusManager
        Mockito.verify(mockStatusManager).add(Mockito.argThat(new ArgumentMatcher<Status>() {
            @Override
            public boolean matches(Status status) {
                return status instanceof ErrorStatus && status.getMessage().contains("null listener");
            }
        }));
    }
}
