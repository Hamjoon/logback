package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addError_11_STest {

    @Test
    public void testAddError() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // the origin object that will be stored in the generated ErrorStatus
        Object origin = new Object();

        // ContextAwareImpl does not have a no‑arg constructor; it requires a Context and an origin object
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        String expectedMessage = "something went wrong";
        RuntimeException expectedThrowable = new RuntimeException("root cause");

        // Act
        impl.addError(expectedMessage, expectedThrowable);

        // Assert
        // Verify that a single ErrorStatus with the correct properties was added to the StatusManager
        verify(mockStatusManager, times(1)).add(argThat(new ArgumentMatcher<Status>() {
            @Override
            public boolean matches(Status status) {
                if (!(status instanceof ErrorStatus)) {
                    return false;
                }
                ErrorStatus es = (ErrorStatus) status;
                return expectedMessage.equals(es.getMessage())
                        && expectedThrowable == es.getThrowable()
                        && origin == es.getOrigin();
            }

            @Override
            public String toString() {
                return "ErrorStatus with message=\"" + expectedMessage + "\" and the given throwable";
            }
        }));

        // No other interactions with the StatusManager should have occurred
        verifyNoMoreInteractions(mockStatusManager);
    }
}
