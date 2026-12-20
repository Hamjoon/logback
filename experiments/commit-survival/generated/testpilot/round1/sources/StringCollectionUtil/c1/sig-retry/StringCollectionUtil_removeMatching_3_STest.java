package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_removeMatching_3_STest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection with a mix of values
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));

        // Remove strings that exactly match the pattern "a*" (the method does **not** treat
        // '*' as a wildcard) and the exact string "cherry"
        StringCollectionUtil.removeMatching(values, "a*", "cherry");

        // After removal only the elements that are not an exact match for the supplied
        // patterns should remain. Since "a*" does not match any element, only "cherry"
        // is removed.
        List<String> expected = Arrays.asList("apple", "banana", "apricot");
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
