package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() throws Exception {
        // Arrange: create the listener and a mock Status
        TrivialStatusListener listener = new TrivialStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list should contain exactly the added status
        // TrivialStatusListener keeps its statuses in a field named "statusList"
        Field listField = TrivialStatusListener.class.getDeclaredField("statusList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) listField.get(listener);

        assertNotNull("The internal status list should not be null", statusList);
        assertEquals("The internal status list should contain exactly one element", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));
    }
}
