package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");

        // First call – obtain the internal copy
        Object[] firstArray = list.toArray();
        assertArrayEquals(new Object[] { "alpha", "beta" }, firstArray);

        // Second call without any modification – should return the same cached array instance
        Object[] secondArray = list.toArray();
        assertSame("toArray should return the cached copy when the list is unchanged",
                firstArray, secondArray);

        // Mutate the returned array and verify that the list itself is unaffected
        firstArray[0] = "changed";
        assertEquals("alpha", list.get(0));

        // Modify the list – this should force a refresh of the internal copy
        list.add("gamma");
        Object[] thirdArray = list.toArray();

        // The new array must be a different instance from the cached one
        assertNotSame("A modification to the list must produce a new array instance",
                firstArray, thirdArray);

        // Verify the contents of the new array reflect the current state of the list
        assertArrayEquals(new Object[] { "alpha", "beta", "gamma" }, thirdArray);
    }
}
