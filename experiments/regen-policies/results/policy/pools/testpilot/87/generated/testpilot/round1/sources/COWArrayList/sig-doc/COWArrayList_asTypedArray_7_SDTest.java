package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_asTypedArray_7_SDTest {

    @Test
    public void testAsTypedArray() {
        // create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // first snapshot
        String[] snapshot1 = list.asTypedArray();

        // verify type, size and content
        assertTrue("Returned array should be a String[]", snapshot1 instanceof String[]);
        assertEquals("Array length should match list size", 3, snapshot1.length);
        assertArrayEquals("Array content should reflect list order", 
                          new String[] {"alpha", "beta", "gamma"}, snapshot1);

        // modify the list after the first snapshot
        list.add("delta");

        // second snapshot
        String[] snapshot2 = list.asTypedArray();

        // the two snapshots must be different instances
        assertNotSame("Each call should return a new array instance", snapshot1, snapshot2);

        // verify the new snapshot reflects the updated list
        assertEquals("Array length should reflect updated list size", 4, snapshot2.length);
        assertArrayEquals("Array content should include the newly added element",
                          new String[] {"alpha", "beta", "gamma", "delta"}, snapshot2);

        // ensure that mutating the returned array does NOT affect the list
        snapshot2[0] = "changed";
        assertEquals("List element should remain unchanged after mutating the returned array",
                     "alpha", list.get(0));
    }
}
