package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BasicStatusManager_getCopyOfStatusList_2_SBTest {

    @Test
    public void testGetCopyOfStatusList() {
        // Arrange: create a manager with a small max size so that the tail buffer is exercised
        BasicStatusManager manager = new BasicStatusManager();
        manager.setMaxSize(2); // tail buffer will hold the most recent 2 statuses

        // Add three distinct status objects
        Status s1 = new InfoStatus("msg1", manager);
        Status s2 = new InfoStatus("msg2", manager);
        Status s3 = new InfoStatus("msg3", manager);
        manager.add(s1);
        manager.add(s2);
        manager.add(s3);

        // Act: obtain a copy of the combined status list
        List<Status> copy1 = manager.getCopyOfStatusList();

        // Assert: the copy contains all three statuses (order is not guaranteed for the test)
        assertThat(copy1, Matchers.hasSize(3));
        assertThat(copy1, Matchers.containsInAnyOrder(s1, s2, s3));

        // Modify the returned list and verify that the manager's internal state is unchanged
        copy1.clear();
        List<Status> copy2 = manager.getCopyOfStatusList();
        assertThat(copy2, Matchers.hasSize(3));
        assertThat(copy2, Matchers.containsInAnyOrder(s1, s2, s3));
    }
}
