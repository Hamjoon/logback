package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class StringCollectionUtil_removeMatching_4_STest {

    @Test
    public void testRemoveMatching() {
        // Initial collection with several elements
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        // Patterns contain two matching entries and one non‑matching entry
        Collection<String> patterns = Arrays.asList("beta", "delta", "epsilon");

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Verify that only the matching entries have been removed
        List<String> expectedAfterRemoval = Arrays.asList("alpha", "gamma");
        assertEquals("Values should contain only non‑matching elements after removal", 
                     expectedAfterRemoval, values);

        // Additional check: calling with an empty pattern collection must leave the list unchanged
        List<String> unchanged = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.removeMatching(unchanged, Collections.emptyList());
        assertEquals("Calling with empty patterns must not modify the collection", 
                     Arrays.asList("one", "two"), unchanged);
    }
}
