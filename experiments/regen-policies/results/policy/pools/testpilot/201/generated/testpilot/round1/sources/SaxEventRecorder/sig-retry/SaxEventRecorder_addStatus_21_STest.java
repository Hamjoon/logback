package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertTrue;

public class SaxEventRecorder_addStatus_21_STest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a recorder with a context and a concrete Status instance
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // InfoStatus is a concrete implementation of Status that supports setOrigin/getOrigin
        InfoStatus status = new InfoStatus("test message", null); // origin will be set by addStatus

        // Act: add the status to the recorder
        recorder.addStatus(status);

        // Assert 1: the recorder should have set itself as the origin of the status
        assertTrue("Origin of the status should be the recorder", status.getOrigin() == recorder);

        // Assert 2: the status should be stored inside the recorder's internal list
        Field statusListField = SaxEventRecorder.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);

        assertTrue("Status list should contain the added status", statusList.contains(status));
        // also demonstrate Hamcrest matcher usage
        assertThat(statusList, hasItem(status));
    }
}
