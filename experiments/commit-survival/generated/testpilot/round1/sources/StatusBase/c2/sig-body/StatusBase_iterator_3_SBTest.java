package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import java.util.Iterator;
import static org.junit.Assert.*;

public class StatusBase_iterator_3_SBTest {

    @Test
    public void testIterator() {
        // Create a parent StatusBase with no children.
        StatusBase parent = new StatusBase();

        // The iterator should be empty initially.
        Iterator<Status> emptyIt = parent.iterator();
        assertNotNull("Iterator must not be null", emptyIt);
        assertFalse("Iterator should have no elements when childrenList is null", emptyIt.hasNext());

        // Add a child status.
        StatusBase child = new StatusBase();
        child.setMessage("child status");
        parent.add(child);

        // The iterator should now contain the added child.
        Iterator<Status> it = parent.iterator();
        assertTrue("Iterator should have at least one element after adding a child", it.hasNext());

        Status retrieved = it.next();
        assertSame("The iterator should return the exact child that was added", child, retrieved);
        assertFalse("Iterator should have no more elements after the single child", it.hasNext());
    }
}
