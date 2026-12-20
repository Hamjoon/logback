package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a recorder with a simple context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: add an info status with a throwable and another without a throwable
        String msgWithThrowable = "info with throwable";
        RuntimeException cause = new RuntimeException("boom");
        recorder.addInfo(msgWithThrowable, cause);

        String msgWithoutThrowable = "info without throwable";
        recorder.addInfo(msgWithoutThrowable, null);

        // Assert: the recorder should contain exactly two Status objects with the expected properties
        List<Status> statusList = recorder.getCopyOfStatusList(); // corrected method name
        assertEquals("Recorder should contain two status entries", 2, statusList.size());

        Status first = statusList.get(0);
        assertEquals("First status level should be INFO", Status.INFO, first.getLevel());
        assertEquals("First status message should match", msgWithThrowable, first.getMessage());
        assertSame("First status throwable should be the one supplied", cause, first.getThrowable());

        Status second = statusList.get(1);
        assertEquals("Second status level should be INFO", Status.INFO, second.getLevel());
        assertEquals("Second status message should match", msgWithoutThrowable, second.getMessage());
        assertNull("Second status throwable should be null", second.getThrowable());
    }
}
