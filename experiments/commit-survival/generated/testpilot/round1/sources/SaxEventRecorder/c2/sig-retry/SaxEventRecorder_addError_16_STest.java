package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SaxEventRecorder#addError(String)}.
 */
public class SaxEventRecorder_addError_16_STest {

    @Test
    public void testAddError() {
        // Arrange: create a real Context and a SaxEventRecorder bound to it
        Context context = new ContextBase();
        // SaxEventRecorder requires a Context in its constructor
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: invoke the method under test
        String errorMessage = "test error message";
        recorder.addError(errorMessage);

        // Assert: the context's StatusManager must contain an ErrorStatus with the given message
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        // there should be at least one status entry
        assertFalse("No status entries were recorded", statusList.isEmpty());

        // find an ErrorStatus with the expected message
        boolean found = statusList.stream()
                .anyMatch(s -> s instanceof ErrorStatus && errorMessage.equals(s.getMessage()));

        assertTrue("Expected an ErrorStatus with message \"" + errorMessage + "\"", found);
    }
}
