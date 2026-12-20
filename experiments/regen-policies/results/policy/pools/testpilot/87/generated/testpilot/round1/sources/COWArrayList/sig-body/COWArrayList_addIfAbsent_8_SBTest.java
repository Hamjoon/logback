package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.util.COWArrayList
// public void addIfAbsent(E e)
// public void addIfAbsent(E e) {
//         underlyingList.addIfAbsent(e);
//         markAsStale();
//     }
public class COWArrayList_addIfAbsent_8_SBTest {

    @Test
    public void testAddIfAbsent() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Verify it starts empty
        assertEquals(0, list.size());

        // Add a new element – should be added
        list.addIfAbsent("first");
        assertEquals(1, list.size());
        assertTrue(list.contains("first"));

        // Add the same element again – size must stay unchanged
        list.addIfAbsent("first");
        assertEquals(1, list.size());

        // Add a different element – should increase size
        list.addIfAbsent("second");
        assertEquals(2, list.size());
        assertTrue(list.contains("second"));
    }
}
