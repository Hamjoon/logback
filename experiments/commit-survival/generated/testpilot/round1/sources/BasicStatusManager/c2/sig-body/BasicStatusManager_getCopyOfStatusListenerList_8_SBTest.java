package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasicStatusManager_getCopyOfStatusListenerList_8_SBTest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Arrange: create a manager and register two listeners
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener1 = new OnConsoleStatusListener();
        StatusListener listener2 = new OnConsoleStatusListener(); // second distinct instance
        manager.add(listener1);
        manager.add(listener2);

        // Act: obtain a copy of the internal listener list
        java.util.List<StatusListener> copy1 = manager.getCopyOfStatusListenerList();

        // Assert: the copy contains exactly the listeners we added
        assertThat(copy1, hasSize(2));
        assertThat(copy1, containsInAnyOrder(listener1, listener2));

        // Act: modify the returned copy (clear it) and obtain a new copy
        copy1.clear();
        java.util.List<StatusListener> copy2 = manager.getCopyOfStatusListenerList();

        // Assert: the manager's internal list is unchanged and a new list instance is returned
        assertThat(copy2, hasSize(2));
        assertThat(copy2, containsInAnyOrder(listener1, listener2));
        assertNotSame("Each call should return a new list instance", copy1, copy2);
    }
}
