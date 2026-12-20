package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_STest {

    @Test
    public void testAddRecoveryListener() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and StatusManager to capture error status
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete minimal subclass of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openFile() { /* no‑op */ }

            @Override
            protected void closeOutputStream() { /* no‑op */ }

            @Override
            public void write(int b) { /* no‑op */ }

            @Override
            public void write(byte[] b) { /* no‑op */ }

            @Override
            public void write(byte[] b, int off, int len) { /* no‑op */ }
        };
        ros.setContext(mockContext);

        // a mock RecoveryListener
        RecoveryListener mockListener = Mockito.mock(RecoveryListener.class);

        // ----- act -----------------------------------------------------------
        // add a valid listener
        ros.addRecoveryListener(mockListener);
        // add a null listener (should generate an error status)
        ros.addRecoveryListener(null);

        // ----- assert --------------------------------------------------------
        // 1) the internal list must contain the added listener
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> listeners = (List<RecoveryListener>) f.get(ros);
        assertTrue("Listener list should contain the added listener", listeners.contains(mockListener));

        // 2) adding a null listener must have produced an ErrorStatus with the expected message
        Mockito.verify(mockStatusManager).add(Mockito.argThat(new ArgumentMatcher<ErrorStatus>() {
            @Override
            public boolean matches(ErrorStatus status) {
                return status != null
                        && status.getMessage() != null
                        && status.getMessage().contains("null listener");
            }
        }));
    }
}
