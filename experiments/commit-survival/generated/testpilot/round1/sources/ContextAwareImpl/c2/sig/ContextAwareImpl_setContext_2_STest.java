package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests for {@link ContextAwareImpl#setContext(Context)}.
 */
public class ContextAwareImpl_setContext_2_STest {

    @Test
    public void testSetContext() {
        // Arrange: mock a Context that returns a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Instance under test
        ContextAwareImpl contextAware = new ContextAwareImpl();

        // Act: set the context and then add an info status
        contextAware.setContext(mockContext);
        String testMessage = "test info message";
        contextAware.addInfo(testMessage);

        // Assert: the mock StatusManager should have received an InfoStatus with the correct
        // message and the correct origin (the ContextAwareImpl instance)
        Mockito.verify(mockStatusManager).add(argThat((Status s) -> {
            if (!(s instanceof InfoStatus)) {
                return false;
            }
            InfoStatus info = (InfoStatus) s;
            return testMessage.equals(info.getMessage()) && info.getOrigin() == contextAware;
        }));
    }
}
