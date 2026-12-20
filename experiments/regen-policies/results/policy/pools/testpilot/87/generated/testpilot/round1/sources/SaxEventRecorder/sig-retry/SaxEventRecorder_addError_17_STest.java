package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_17_STest {

    @Test
    public void testAddError() {
        // Arrange: create a mock Context and a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // SaxEventRecorder requires a Context in its constructor
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        String errorMessage = "test error message";
        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test
        recorder.addError(errorMessage, cause);

        // Assert: verify that the recorder added an ErrorStatus with the correct
        // message and throwable to the StatusManager obtained from the Context
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(Mockito.argThat(
                (Status s) -> s instanceof ErrorStatus
                        && errorMessage.equals(s.getMessage())
                        && cause == s.getThrowable()
        ));
    }
}
