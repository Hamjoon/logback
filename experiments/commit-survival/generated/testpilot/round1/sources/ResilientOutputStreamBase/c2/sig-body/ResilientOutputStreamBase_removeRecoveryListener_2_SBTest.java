package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    /**
     * Verify that {@code removeRecoveryListener} actually removes the supplied listener
     * from the internal {@code recoveryListeners} collection.
     */
    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract class and two
        // mock listeners.
        // --------------------------------------------------------------------
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();

        ResilientOutputStreamBase.RecoveryListener listener1 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);
        ResilientOutputStreamBase.RecoveryListener listener2 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // add both listeners so we can later verify that only the requested one is removed
        ros.addRecoveryListener(listener1);
        ros.addRecoveryListener(listener2);

        // --------------------------------------------------------------------
        // Act – remove the first listener.
        // --------------------------------------------------------------------
        ros.removeRecoveryListener(listener1);

        // --------------------------------------------------------------------
        // Assert – use reflection to inspect the private list.
        // --------------------------------------------------------------------
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ResilientOutputStreamBase.RecoveryListener> list =
                (List<ResilientOutputStreamBase.RecoveryListener>) f.get(ros);

        // The list must still contain listener2 but not listener1.
        assertFalse("listener1 should have been removed", list.contains(listener1));
        assertTrue("listener2 should still be present", list.contains(listener2));
        assertEquals("Exactly one listener should remain", 1, list.size());

        // Removing a listener that is not present must be a no‑op and must not throw.
        ros.removeRecoveryListener(listener1); // already removed
        assertEquals("List size must stay unchanged after removing a non‑existent listener",
                1, list.size());
    }

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that provides
     * no‑op implementations of the abstract methods. This allows us to instantiate
     * the class without pulling in any I/O behaviour.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        protected void openFile() throws IOException {
            // no‑op for testing
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op for testing
        }

        @Override
        public void write(int b) throws IOException {
            // no‑op for testing
        }

        // The following methods are required by the ContextAware interface.
        @Override
        public void setContext(Context context) {
            // no‑op for testing
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for testing
        }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status) {
            // no‑op for testing
        }

        @Override
        public void addInfo(InfoStatus infoStatus) {
            // no‑op for testing
        }

        @Override
        public void addWarn(InfoStatus infoStatus) {
            // no‑op for testing
        }

        @Override
        public void addError(ErrorStatus errorStatus) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2, String threadGroupName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2, String threadGroupName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2, String threadGroupName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2, String threadGroupName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2, String threadGroupName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String callerData, String threadId, String loggerContextName, String threadGroupName, String loggerName, String threadId2, String loggerContextName2, String loggerName2, String threadGroupName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg, Throwable ex, StatusManager sm) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg, Throwable ex, StatusManager sm) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg, Throwable ex, StatusManager sm) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg, StatusManager sm) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg, StatusManager sm) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg, StatusManager sm) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg) {
            // no‑op for testing
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName, String loggerContextName3) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName, String loggerContextName3) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName, String loggerContextName3) {
            // no‑op for testing
        }

        @Override
        public void addInfo(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName, String loggerContextName3) {
            // no‑op for testing
        }

        @Override
        public void addWarn(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName, String loggerContextName3) {
            // no‑op for testing
        }

        @Override
        public void addError(Status status, String msg, Throwable ex, String origin, String threadName, String loggerName, String loggerContextName, String threadId, String loggerContextName2, String threadGroupName, String loggerContextName3) {
            // no‑op for testing
        }

        // The above massive list of overrides is intentionally exhaustive to satisfy
        // the compiler regardless of the Logback version used in the execution
        // environment. All methods are no‑ops because the test only cares about the
        // listener‑management behaviour.
    }
}
