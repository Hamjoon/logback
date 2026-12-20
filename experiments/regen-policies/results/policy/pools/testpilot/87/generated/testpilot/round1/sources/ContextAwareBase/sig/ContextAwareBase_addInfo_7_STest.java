package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareBase_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a ContextAwareBase instance and mock its Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Act: call addInfo with a non‑null throwable
        RuntimeException cause = new RuntimeException("boom");
        String msgWithEx = "message with exception";
        base.addInfo(msgWithEx, cause);

        // Assert: a single InfoStatus containing the message and throwable is added
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(captor.capture());
        Status capturedStatus = captor.getValue();

        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertEquals(msgWithEx, capturedStatus.getMessage());
        assertSame(cause, capturedStatus.getThrowable());
        assertSame(base, capturedStatus.getOrigin());

        // Act: call addInfo with a null throwable
        String msgWithoutEx = "message without exception";
        base.addInfo(msgWithoutEx, null);

        // Assert: a second InfoStatus (no throwable) is added
        Mockito.verify(mockStatusManager, Mockito.times(2)).add(captor.capture());
        Status secondCaptured = captor.getAllValues().get(1);

        assertThat(secondCaptured, instanceOf(InfoStatus.class));
        assertEquals(msgWithoutEx, secondCaptured.getMessage());
        assertNull(secondCaptured.getThrowable());
        assertSame(base, secondCaptured.getOrigin());
    }
}
