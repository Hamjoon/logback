package ch.qos.logback.core.status;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusImpl;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_STest {

    @Test
    public void testGetEffectiveLevel() {
        // parent with a lower level (INFO)
        StatusImpl parent = new StatusImpl(Status.INFO, "parent");
        // child with a higher level (ERROR)
        StatusImpl child = new StatusImpl(Status.ERROR, "child");

        // attach parent
        child.setParent(parent);

        // effective level should be the higher of the two (ERROR)
        assertEquals(Status.ERROR, child.getEffectiveLevel());

        // now make parent more severe than child
        parent.setLevel(Status.ERROR);
        child.setLevel(Status.WARN);

        // effective level should now reflect the parent's level (ERROR)
        assertEquals(Status.ERROR, child.getEffectiveLevel());

        // finally, when child is more severe than parent again
        parent.setLevel(Status.INFO);
        child.setLevel(Status.ERROR);

        // effective level should be child's own level (ERROR)
        assertEquals(Status.ERROR, child.getEffectiveLevel());
    }
}
