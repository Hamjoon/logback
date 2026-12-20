package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.util.COWArrayList
// public boolean remove(Object o)
public class COWArrayList_remove_10_STest {

    @Test
    public void testRemove() {
        // Arrange: create a list with a few elements.
        // COWArrayList does not provide a zero‑argument constructor, so we
        // initialise it with an empty backing ArrayList.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act: remove an element that is present.
        boolean removed = list.remove("beta");

        // Assert: remove should report success and the list should be updated.
        assertTrue("remove should return true for an existing element", removed);
        assertEquals("list size should decrease after removal", 2, list.size());
        assertFalse("removed element should no longer be present", list.contains("beta"));
        assertTrue("remaining elements should still be present", list.contains("alpha"));
        assertTrue("remaining elements should still be present", list.contains("gamma"));

        // Act: attempt to remove an element that is not present.
        boolean notRemoved = list.remove("delta");

        // Assert: remove should report failure and the list should stay unchanged.
        assertFalse("remove should return false when the element is absent", notRemoved);
        assertEquals("list size should remain unchanged after failed removal", 2, list.size());
        assertThat("list contents should be unchanged", list, Matchers.contains("alpha", "gamma"));
    }
}
