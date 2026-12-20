package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(Collection, String[])}.
 */
public class StringCollectionUtil_removeMatching_3_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a mutable collection with a mix of values
        List<String> values = new ArrayList<>();
        values.add("apple");
        values.add("banana");
        values.add("apricot");
        values.add("cherry");
        values.add("date");

        // Patterns: strings starting with 'a' OR ending with 'rry'
        String[] patterns = new String[] { "^a.*", ".*rry$" };

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the non‑matching elements should remain
        List<String> expected = new ArrayList<>();
        expected.add("banana");
        expected.add("date");

        assertEquals("The collection should contain only the non‑matching elements",
                     expected, values);
    }
}
