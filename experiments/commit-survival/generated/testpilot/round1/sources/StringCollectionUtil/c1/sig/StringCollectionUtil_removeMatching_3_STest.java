package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_removeMatching_3_STest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection with a mix of values
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));

        // Remove strings that start with "a" (wild‑card) and the exact string "cherry"
        StringCollectionUtil.removeMatching(values, "a*", "cherry");

        // After removal only "banana" should remain
        List<String> expected = Collections.singletonList("banana");
        assertEquals("Only non‑matching elements should remain after removal", expected, values);

        // Calling the method with no patterns must leave the collection unchanged
        List<String> beforeNoPattern = new ArrayList<>(values);
        StringCollectionUtil.removeMatching(values);
        assertEquals("Calling with no patterns must not modify the collection", beforeNoPattern, values);

        // The method should tolerate a null collection without throwing an exception
        try {
            StringCollectionUtil.removeMatching(null, "b*");
        } catch (Exception e) {
            fail("Method should handle a null collection gracefully, but threw: " + e);
        }
    }
}
