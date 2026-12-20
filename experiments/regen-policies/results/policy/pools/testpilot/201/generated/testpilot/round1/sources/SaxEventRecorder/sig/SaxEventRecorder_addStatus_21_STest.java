package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertTrue;

public class SaxEventRecorder_addStatus_21_STest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a recorder with a context and a mock Status
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase());

        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the status
        recorder.addStatus(mockStatus);

        // Assert 1: the recorder should have set itself as the origin of the status
        Mockito.verify(mockStatus).setOrigin(recorder);

        // Assert 2: the status should be stored inside the recorder's internal list
        Field statusListField = SaxEventRecorder.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);

        assertTrue("Status list should contain the added status", statusList.contains(mockStatus));
        // also demonstrate Hamcrest matcher usage
        assertThat(statusList, hasItem(mockStatus));
    }
}
