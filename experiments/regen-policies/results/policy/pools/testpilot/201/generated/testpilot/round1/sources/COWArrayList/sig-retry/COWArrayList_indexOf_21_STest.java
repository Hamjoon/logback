package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_indexOf_21_STest {

    @Test
    public void testIndexOf() {
        // Empty list should return -1 for any query
        COWArrayList<String> empty = new COWArrayList<String>(new String[0]);
        assertEquals(-1, empty.indexOf("anything"));

        // Populate list with several elements, including a duplicate
        COWArrayList<String> list = new COWArrayList<String>(new String[0]);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("beta"); // duplicate entry

        // indexOf should return the index of the first occurrence
        assertEquals(1, list.indexOf("beta"));

        // element that is not present should yield -1
        assertEquals(-1, list.indexOf("delta"));

        // Verify that null values are handled correctly
        list.add(null);
        assertEquals(4, list.indexOf(null));

        // A list that never contained null should still return -1 for null queries
        COWArrayList<Integer> intList = new COWArrayList<Integer>(new Integer[0]);
        intList.add(1);
        intList.add(2);
        assertEquals(-1, intList.indexOf(null));
    }
}
