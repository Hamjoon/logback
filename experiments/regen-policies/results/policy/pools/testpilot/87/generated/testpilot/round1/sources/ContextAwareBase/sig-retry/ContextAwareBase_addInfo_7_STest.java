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

        // Act: call addInfo with a null throwable
        String msgWithoutEx = "message with {} exception";
        base.addInfo(msgWithoutEx, null);

        // Assert: capture the two Status objects that were added
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(2)).add(captor.capture());

        // First call – throwable present
        Status firstCaptured = captor.getAllValues().get(0);
        assertThat(firstCaptured, instanceOf(InfoStatus.class));
        assertEquals(msgWithEx, firstCaptured.getMessage());
        assertSame(cause, firstCaptured.getThrowable());
        assertSame(base, firstCaptured.getOrigin());

        // Second call – throwable absent (Logback substitutes an empty placeholder)
        Status secondCaptured = captor.getAllValues().get(1);
        assertThat(secondCaptured, instanceOf(InfoStatus.class));
        // When the throwable is null Logback replaces the {} placeholder with an empty string
        assertEquals("message with[] exception", secondCaptured.getMessage());
        assertNull(secondCaptured.getThrowable());
        assertSame(base, secondCaptured.getOrigin());
    }
}
