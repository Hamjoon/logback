package ch.qos.logback.core;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class BasicStatusManager_add_1_SDTest {

    @Test
    public void testAdd() {
        // Arrange: create manager, listener and status objects
        BasicStatusManager manager = new BasicStatusManager();
        // limit the buffer size to keep the test deterministic
        manager.setMaxSize(10);

        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener);

        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the status
        manager.add(mockStatus);

        // Assert: listener should have been notified exactly once with the same status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(mockStatus);

        // Assert: the manager's internal status list should contain the added status
        List<Status> statusList = manager.getCopyOfStatusList();
        assertThat(statusList, hasSize(1));
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));
    }
}
