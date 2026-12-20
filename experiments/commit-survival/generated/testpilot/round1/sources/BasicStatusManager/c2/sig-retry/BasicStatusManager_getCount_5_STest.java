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

        // add many more statuses; BasicStatusManager counts *all* added statuses,
        // not only those kept in the internal cyclic buffer.
        int extra = 200;
        for (int i = 0; i < extra; i++) {
            manager.add(new InfoStatus("extra-" + i, this));
        }

        int expectedFinalCount = 5 + extra; // 5 from the first loop + 200 extra
        int actualFinalCount = manager.getCount();

        assertEquals("Final count should reflect the total number of added statuses",
                expectedFinalCount, actualFinalCount);
    }
}
