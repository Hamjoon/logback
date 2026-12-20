package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Fixed test for {@link COWArrayList#toArray(Object[])}.
 *
 * The original test failed to compile because the diamond operator could not
 * infer the generic type arguments for {@code COWArrayList}.  The class does
 * not provide a zero‑argument constructor in the version used for the test,
 * but it does provide a constructor that accepts a {@code Collection}.  By
 * passing an empty collection we obtain a correctly typed, empty list and
 * avoid the compilation error.
 */
public class COWArrayList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Prepare a COWArrayList with three elements.
        // Use the constructor that accepts a Collection to avoid the diamond‑operator issue.
        COWArrayList<String> list = new COWArrayList<>(Collections.emptyList());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // -------------------------------------------------
        // 1. Supplying an array that is larger than the list
        // -------------------------------------------------
        String[] larger = new String[5];               // size > list.size()
        String[] resultLarge = list.toArray(larger);   // should reuse the supplied array

        // The same array instance must be returned
        assertSame(
                "When the supplied array is large enough, the same array should be returned",
                larger, resultLarge);

        // Verify the elements are correctly copied
        assertEquals("alpha", resultLarge[0]);
        assertEquals("beta",  resultLarge[1]);
        assertEquals("gamma", resultLarge[2]);

        // The element immediately after the last one must be set to null
        assertNull("The first unused slot must be set to null", resultLarge[3]);

        // -------------------------------------------------
        // 2. Supplying an array that is smaller than the list
        // -------------------------------------------------
        String[] smaller = new String[2];               // size < list.size()
        String[] resultSmall = list.toArray(smaller);   // must allocate a new array

        // A new array instance must be created
        assertNotSame(
                "When the supplied array is too small, a new array should be allocated",
                smaller, resultSmall);

        // The new array must contain exactly the list elements
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, resultSmall);

        // -------------------------------------------------
        // 3. Ensure the returned array is a snapshot (copy‑on‑write semantics)
        // -------------------------------------------------
        list.add("delta"); // modify the list after toArray calls

        // The previously obtained snapshot must remain unchanged
        assertEquals("Snapshot size must stay unchanged", 3, resultSmall.length);
        assertEquals("Last element of the snapshot must still be 'gamma'",
                "gamma", resultSmall[2]);
    }
}
