package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addWarn_9_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange ------------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of ContextAwareImpl (it is not abstract)
        ContextAwareImpl contextAware = new ContextAwareImpl() {
            // expose the protected getOrigin() for verification
            @Override
            public String getOrigin() {
                return super.getOrigin();
            }
        };
        // Inject the mocked context
        contextAware.setContext(mockContext);

        String testMessage = "Something went wrong";
        RuntimeException testException = new RuntimeException("Root cause");

        // Act ----------------------------------------------------------------
        contextAware.addWarn(testMessage, testException);

        // Assert -------------------------------------------------------------
        // Capture the status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(WarnStatus.class));
        WarnStatus warnStatus = (WarnStatus) captured;

        // Verify message, throwable and origin
        assertEquals(testMessage, warnStatus.getMessage());
        assertSame(testException, warnStatus.getThrowable());
        assertEquals(contextAware.getOrigin(), warnStatus.getOrigin());
    }
}
