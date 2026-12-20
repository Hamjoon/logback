package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;

/**
 * Tests for {@link StatusBase#iterator()}.
 *
 * <p>
 * {@code StatusBase} is abstract, therefore we use the concrete {@link InfoStatus}
 * subclass for the test instances.
 * </p>
 */
public class StatusBase_iterator_3_SBTest {

    @Test
    public void testIterator() {
        // Create a fresh concrete StatusBase instance – childrenList is initially null.
        StatusBase statusBase = new InfoStatus("parent", this);

        // 1. When no children have been added, iterator should be empty.
        Iterator<Status> emptyIter = statusBase.iterator();
        assertNotNull("Iterator must not be null", emptyIter);
        assertThat("Iterator should have no elements when childrenList is null",
                emptyIter.hasNext(), Matchers.is(false));

        // 2. Add a child status and verify that iterator now returns it.
        StatusBase child = new InfoStatus("child", this);
        statusBase.add(child); // this lazily creates childrenList and adds the child

        Iterator<Status> iter = statusBase.iterator();
        assertNotNull("Iterator after adding a child must not be null", iter);
        assertThat("Iterator should have at least one element after adding a child",
                iter.hasNext(), Matchers.is(true));

        // The first (and only) element should be the child we added.
        Status first = iter.next();
        assertSame("The iterator should return the child that was added", child, first);
        assertThat("Iterator should be exhausted after the single element",
                iter.hasNext(), Matchers.is(false));
    }
}
