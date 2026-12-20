package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_asTypedArray_7_STest {

    @Test
    public void testAsTypedArray() {
        // ---- test with a populated list ----
        // COWArrayList does not provide a zero‑argument constructor, so we
        // instantiate it with an empty backing array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // obtain the typed array
        String[] array1 = list.asTypedArray();

        // verify contents and order
        assertArrayEquals(new String[] { "first", "second" }, array1);

        // the returned array must be a copy – mutating it must not affect the list
        array1[0] = "changed";
        assertEquals("first", list.get(0));

        // each call should return a new array instance
        String[] array2 = list.asTypedArray();
        assertNotSame(array1, array2);
        assertArrayEquals(new String[] { "first", "second" }, array2);

        // ---- test with an empty list ----
        COWArrayList<Integer> emptyList = new COWArrayList<>(new Integer[0]);
        Integer[] emptyArray = emptyList.asTypedArray();
        assertEquals(0, emptyArray.length);
    }
}
