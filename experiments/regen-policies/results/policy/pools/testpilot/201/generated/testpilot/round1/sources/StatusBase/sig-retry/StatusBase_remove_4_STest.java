package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusBase_remove_4_STest {

    @Test
    public void testRemove() {
        // create a parent status object (concrete implementation)
        Status parent = new Status(Status.INFO, "parent", null);

        // create a child status object and add it to the parent
        Status child = new Status(Status.INFO, "child", null);
        parent.add(child);

        // verify that the child is present before removal
        assertThat(parent.getCopyOfStatusList(), hasItem(child));

        // remove the child and verify the return value and that it is no longer present
        boolean removed = parent.remove(child);
        assertTrue("remove should return true for an existing child", removed);
        assertThat(parent.getCopyOfStatusList(), not(hasItem(child)));

        // attempt to remove a status that is not present and verify the return value
        Status nonExisting = new Status(Status.WARN, "non‑existing", null);
        boolean notRemoved = parent.remove(nonExisting);
        assertFalse("remove should return false when the status is not present", notRemoved);
    }
}
