package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_STest {

    @Test
    public void testGetCount() {
        BasicStatusManager manager = new BasicStatusManager();

        // initially empty
        assertEquals("Initial count should be 0", 0, manager.getCount());

        // add a few statuses and verify the count increments accordingly
        for (int i = 1; i <= 5; i++) {
            manager.add(new InfoStatus("msg-" + i, this));
            assertEquals("Count after adding " + i + " status(es) should be " + i,
                    i, manager.getCount());
        }

        // add many more statuses to exceed the default cyclic buffer capacity (128)
        // The count must never exceed that capacity.
        for (int i = 0; i < 200; i++) {
            manager.add(new InfoStatus("extra-" + i, this));
        }

        int finalCount = manager.getCount();
        assertTrue("Final count should not exceed the buffer capacity (128), but was " + finalCount,
                finalCount <= 128);
    }
}
