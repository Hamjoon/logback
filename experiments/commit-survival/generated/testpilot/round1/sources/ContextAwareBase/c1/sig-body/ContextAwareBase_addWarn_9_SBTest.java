package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addWarn_9_SBTest {

    /**
     * Verifies that {@link ContextAwareBase#addWarn(String, Throwable)} creates a {@link WarnStatus}
     * with the supplied message, throwable and the correct origin, and forwards it to the
     * {@link StatusManager} obtained from the {@link Context}.
     */
    @Test
    public void testAddWarn() {
        // ----- arrange -------------------------------------------------------
        // a concrete subclass of ContextAwareBase (the class under test)
        class TestAware extends ContextAwareBase { }

        TestAware aware = new TestAware();

        // mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // inject the mocked context
        aware.setContext(mockContext);

        String warnMessage = "something went wrong";
        RuntimeException cause = new RuntimeException("root cause");

        // ----- act -----------------------------------------------------------
        aware.addWarn(warnMessage, cause);

        // ----- assert ---------------------------------------------------------
        // capture the Status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();

        // it must be a WarnStatus
        assertThat(captured, instanceOf(WarnStatus.class));

        // message must match
        assertEquals(warnMessage, captured.getMessage());

        // throwable must be the same instance we passed
        assertSame(cause, captured.getThrowable());

        // origin must be the declared origin of the ContextAwareBase instance
        assertEquals(aware.getDeclaredOrigin(), captured.getOrigin());
    }
}
