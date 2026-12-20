package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(java.util.Collection, String...)}.
 */
public class StringCollectionUtil_removeMatching_3_SBTest {

    @Test
    public void testRemoveMatching() {
        // -----------------------------------------------------------------
        // 1. Verify that elements matching any of the supplied regex patterns
        //    are removed from the collection.
        // -----------------------------------------------------------------
        List<String> fruits = new ArrayList<>(Arrays.asList(
                "apple",   // matches "^a.*"
                "banana",  // does NOT match any pattern
                "cherry",  // matches ".*y$"
                "date"     // matches ".*e$"
        ));

        String[] patterns = new String[] { "^a.*", ".*y$", ".*e$" };
        StringCollectionUtil.removeMatching(fruits, patterns);

        // After removal only "banana" should remain.
        assertEquals("Only one element should remain after removal", 1, fruits.size());
        assertTrue("Remaining element should be 'banana'", fruits.contains("banana"));

        // -----------------------------------------------------------------
        // 2. Verify that calling the method with no patterns leaves the
        //    collection untouched.
        // -----------------------------------------------------------------
        List<String> colors = new ArrayList<>(Arrays.asList("red", "green", "blue"));
        StringCollectionUtil.removeMatching(colors); // no patterns supplied
        assertThat("Collection should be unchanged when no patterns are given",
                colors, Matchers.containsInAnyOrder("red", "green", "blue"));
    }
}
