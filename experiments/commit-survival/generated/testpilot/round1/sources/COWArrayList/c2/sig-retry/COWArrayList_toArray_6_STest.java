package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1) Exact‑size array – the same instance must be returned and filled correctly
        String[] exact = new String[3];
        String[] exactResult = list.toArray(exact);
        assertSame("When the supplied array fits exactly, the same array should be returned",
                exact, exactResult);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, exactResult);

        // 2) Larger array – the same instance is returned, elements after the list size are set to null
        String[] larger = new String[5];
        larger[3] = "shouldBeCleared";
        larger[4] = "alsoCleared";
        String[] largerResult = list.toArray(larger);
        assertSame("When the supplied array is larger, the same array should be returned",
                larger, largerResult);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma", null, null }, largerResult);

        // 3) Smaller array – a new array of the correct runtime type must be created
        String[] smaller = new String[2];
        String[] smallerResult = list.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, smallerResult);
        assertThat(smallerResult, is(arrayContaining("alpha", "beta", "gamma")));
        assertEquals("The new array must have the same runtime component type as the supplied array",
                smaller.getClass().getComponentType(),
                smallerResult.getClass().getComponentType());
    }
}
