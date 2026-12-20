package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_addError_17_STest {

    @Test
    public void testAddError() {
        // Arrange: create a recorder and a mock context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);

        String errorMessage = "test error message";
        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test
        recorder.addError(errorMessage, cause);

        // Assert: the recorder must have recorded exactly one error status
        List<Status> statusList = recorder.getStatusList();
        assertNotNull("Status list should not be null", statusList);
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        // It should be an ErrorStatus (or at least have level ERROR)
        assertThat(recordedStatus, instanceOf(ErrorStatus.class));
        // Message must match the one supplied
        assertEquals("Message stored in status must match", errorMessage, recordedStatus.getMessage());
        // Throwable must be the same instance that was passed in
        assertSame("Throwable stored in status must be the same as the one supplied", cause, recordedStatus.getThrowable());

        // Additionally, verify that the recorder delegated the call to its ContextAwareImpl
        // (the ContextAwareImpl adds the status to the context's StatusManager, which we can verify via mock)
        Mockito.verify(mockContext, Mockito.atLeastOnce()).addStatus(Mockito.argThat(
                s -> s == recordedStatus
        ));
    }
}
