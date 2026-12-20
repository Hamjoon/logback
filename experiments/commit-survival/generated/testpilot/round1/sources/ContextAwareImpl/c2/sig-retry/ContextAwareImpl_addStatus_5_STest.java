package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ContextAwareImpl#addStatus(Status)}.
 */
public class ContextAwareImpl_addStatus_5_STest {

    @Test
    public void testAddStatus() throws Exception {
        // ---------- Scenario 1: Context is present ----------
        // The constructor of ContextAwareImpl requires a Context and an origin object.
        ContextAwareImpl awareWithContext = new ContextAwareImpl(null, new Object());

        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Wire the mock context into the ContextAwareImpl instance
        awareWithContext.setContext(mockContext);

        // Create a status and add it
        InfoStatus infoStatus = new InfoStatus("info message", awareWithContext);
        awareWithContext.addStatus(infoStatus);

        // Verify that the status was delegated to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(infoStatus);

        // ---------- Scenario 2: No Context (fallback to internal list) ----------
        ContextAwareImpl awareWithoutContext = new ContextAwareImpl(null, new Object());

        // Create a status and add it
        WarnStatus warnStatus = new WarnStatus("warning message", awareWithoutContext);
        awareWithoutContext.addStatus(warnStatus);

        // The internal status list is a private field; obtain it via reflection
        Field statusListField = ContextAwareImpl.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> internalStatuses = (List<Status>) statusListField.get(awareWithoutContext);

        // The status should be stored in the internal list
        assertThat("Internal status list should contain the added warning status",
                internalStatuses, Matchers.hasItem(warnStatus));

        // Ensure that the list size is exactly 1 (no other statuses were added)
        assertEquals("Exactly one status should be stored internally", 1, internalStatuses.size());
    }
}
