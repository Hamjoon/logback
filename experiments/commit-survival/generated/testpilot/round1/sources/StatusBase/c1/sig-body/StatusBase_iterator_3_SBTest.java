package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link StatusBase#iterator()}.
 */
public class StatusBase_iterator_3_SBTest {

    @Test
    public void testIterator() {
        // -----------------------------------------------------------------
        // 1. When no children have been added the iterator must be empty.
        // -----------------------------------------------------------------
        StatusBase emptyStatus = new StatusBase() { };
        Iterator<Status> emptyIter = emptyStatus.iterator();
        assertFalse("Iterator should be empty when no children are present", emptyIter.hasNext());

        // -----------------------------------------------------------------
        // 2. When a child status is added the iterator must return it.
        // -----------------------------------------------------------------
        StatusBase withChild = new StatusBase() { };
        Status mockChild = Mockito.mock(Status.class);
        withChild.add(mockChild); // populate the protected childrenList

        Iterator<Status> childIter = withChild.iterator();
        assertTrue("Iterator should have at least one element after adding a child", childIter.hasNext());
        assertSame("Iterator should return the exact child that was added", mockChild, childIter.next());
        assertFalse("Iterator should be exhausted after the single element", childIter.hasNext());
    }
}
