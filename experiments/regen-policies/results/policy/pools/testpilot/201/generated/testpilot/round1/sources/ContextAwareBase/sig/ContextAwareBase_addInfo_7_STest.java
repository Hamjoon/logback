package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

public class ContextAwareBase_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a ContextAwareBase and wire a mock Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        String testMessage = "sample info message";
        RuntimeException testException = new RuntimeException("boom");

        // Act: invoke the method under test
        base.addInfo(testMessage, testException);

        // Assert: verify that an InfoStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(InfoStatus.class));

        InfoStatus infoStatus = (InfoStatus) capturedStatus;
        assertEquals(testMessage, infoStatus.getMessage());
        assertSame(testException, infoStatus.getThrowable());
        assertSame(base, infoStatus.getOrigin());
    }
}
