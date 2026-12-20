package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_18_SBTest {

    @Test
    public void testAddError() {
        // Arrange: create a real Context and pass it to the recorder's constructor
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: invoke the method under test
        RuntimeException cause = new RuntimeException("cause");
        recorder.addError("my error", cause);

        // Assert: the context's StatusManager must contain an ErrorStatus with the same
        // message and throwable that we supplied.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse("No statuses were recorded", statusList.isEmpty());

        boolean found = false;
        for (Status s : statusList) {
            if (s instanceof ErrorStatus) {
                ErrorStatus es = (ErrorStatus) s;
                if ("my error".equals(es.getMessage()) && cause == es.getThrowable()) {
                    found = true;
                    break;
                }
            }
        }
        assertTrue("Expected an ErrorStatus with the supplied message and throwable", found);
    }
}
