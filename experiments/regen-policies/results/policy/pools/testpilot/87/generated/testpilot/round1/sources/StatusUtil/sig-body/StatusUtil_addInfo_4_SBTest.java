package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusUtil_addInfo_4_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Define caller and message
        Object caller = new Object();
        String message = "Test info message";

        // Act: invoke the method under test
        statusUtil.addInfo(caller, message);

        // Assert: verify that a status was added to the manager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(captor.capture());

        Status captured = captor.getValue();
        assertThat(captured, instanceOf(InfoStatus.class));
        assertThat(captured.getMessage(), is(message));
        assertThat(captured.getOrigin(), is(caller));
    }
}
