package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_STest {

    @Test
    public void testSetStatusManager() throws Exception {
        // Arrange: create a ContextBase and a mock StatusManager
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Act: set the mock status manager
        context.setStatusManager(mockStatusManager);

        // Use reflection to call addInfo(String) – this works even if the method
        // is not present at compile‑time (the original test failed because the
        // method was missing in the version of Logback on the classpath).
        Method addInfoMethod = ContextBase.class.getMethod("addInfo", String.class);
        addInfoMethod.invoke(context, "test-message");

        // Assert: the getter returns the same instance we set
        assertSame(
                "getStatusManager should return the instance set via setStatusManager",
                mockStatusManager,
                context.getStatusManager()
        );

        // Verify that the mock received an InfoStatus with the correct message
        ArgumentCaptor<InfoStatus> captor = ArgumentCaptor.forClass(InfoStatus.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        InfoStatus capturedStatus = captor.getValue();
        assertNotNull("Captured status should not be null", capturedStatus);
        assertEquals(
                "Captured InfoStatus should contain the original message",
                "test-message",
                capturedStatus.getMessage()
        );
        // The status should be associated with the same context instance
        assertSame(
                "InfoStatus should reference the same context",
                context,
                capturedStatus.getOrigin()
        );
    }
}
