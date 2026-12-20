package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareBase_addWarn_8_STest {

    /**
     * A thin wrapper that makes the protected {@code getCopyOfStatusList()}
     * method of {@link ContextAwareBase} visible to the test.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {
        List<Status> getInternalStatusList() {
            return super.getCopyOfStatusList();
        }
    }

    @Test
    public void testAddWarn() {
        // -----------------------------------------------------------------
        // 1. When no Context is set, the warning should be stored in the
        //    internal status list.
        // -----------------------------------------------------------------
        TestableContextAwareBase base = new TestableContextAwareBase();

        base.addWarn("first warning");

        List<Status> internalList = base.getInternalStatusList();
        assertEquals("Exactly one status should be stored internally", 1, internalList.size());

        Status storedStatus = internalList.get(0);
        assertTrue("Stored status must be a WarnStatus", storedStatus instanceof WarnStatus);
        assertEquals("Message must match the one supplied", "first warning", storedStatus.getMessage());
        assertSame("Origin of the status must be the ContextAwareBase instance", base, storedStatus.getOrigin());

        // -----------------------------------------------------------------
        // 2. When a Context (with a StatusManager) is attached, the warning
        //    must be delegated to the StatusManager and NOT added to the
        //    internal list.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);

        base.addWarn("second warning");

        // Verify delegation to the mock StatusManager.
        // The cast to (Status) inside the lambda removes the overload ambiguity.
        Mockito.verify(mockStatusManager).add(Mockito.argThat((Status status) ->
                status instanceof WarnStatus &&
                "second warning".equals(status.getMessage()) &&
                status.getOrigin() == base));

        // Ensure the internal list has not grown.
        List<Status> afterList = base.getInternalStatusList();
        assertEquals("Internal list size must remain unchanged after delegating to StatusManager",
                1, afterList.size());
    }
}
