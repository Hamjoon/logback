package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_indexOf_21_SBTest {

    @Test
    public void testIndexOf() {
        // Arrange: create a COWArrayList and populate it with a mix of values, including null
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");
        list.add(null);
        list.add("gamma");

        // Act & Assert: verify that indexOf returns the correct positions
        assertEquals("First element should be at index 0", 0, list.indexOf("alpha"));
        assertEquals("Second element should be at index 1", 1, list.indexOf("beta"));
        assertEquals("Null element should be at index 2", 2, list.indexOf(null));
        assertEquals("Fourth element should be at index 3", 3, list.indexOf("gamma"));

        // Act & Assert: element not present should yield -1
        assertEquals("Missing element should return -1", -1, list.indexOf("delta"));
    }
}
