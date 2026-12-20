package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareBase_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareBase and inject a mock StatusManager via a mock Context
        ContextAwareBase caBase = new ContextAwareBase();

        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The ContextAwareBase picks up the StatusManager from the Context
        caBase.setContext(mockContext);

        String warningMessage = "test warning";

        // Act: invoke addWarn
        caBase.addWarn(warningMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertThat(capturedStatus.getMessage(), is(warningMessage));
        // The origin of the status should be the ContextAwareBase instance itself
        assertThat(capturedStatus.getOrigin(), sameInstance(caBase));
    }
}
