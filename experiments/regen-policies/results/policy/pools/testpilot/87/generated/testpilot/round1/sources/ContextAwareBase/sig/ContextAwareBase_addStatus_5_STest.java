package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

public class ContextAwareBase_addStatus_5_STest {

    @Test
    public void testAddStatus() {
        // Arrange: create a ContextAwareBase instance and wire a mocked Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Act: add a status
        Status status = new InfoStatus("test info", base);
        base.addStatus(status);

        // Assert: the status should be delegated to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(status);
    }
}
