package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class StringCollectionUtil_removeMatching_4_SBTest {

    @Test
    public void testRemoveMatching() {
        // Scenario 1: patterns match several entries, leaving only non‑matching ones.
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        Collection<String> patterns = Arrays.asList("a.*", ".*y"); // "apple", "apricot", "cherry" should be removed
        StringCollectionUtil.removeMatching(values, patterns);
        // After removal only "banana" remains
        assertThat(values, Matchers.contains("banana"));

        // Scenario 2: empty pattern collection – nothing should be removed.
        List<String> values2 = new ArrayList<>(Arrays.asList("dog", "cat"));
        Collection<String> emptyPatterns = Collections.emptyList();
        StringCollectionUtil.removeMatching(values2, emptyPatterns);
        assertThat(values2, Matchers.containsInAnyOrder("dog", "cat"));

        // Scenario 3: pattern that matches nothing – collection stays unchanged.
        List<String> values3 = new ArrayList<>(Arrays.asList("red", "green", "blue"));
        Collection<String> noMatchPattern = Collections.singleton("z.*");
        StringCollectionUtil.removeMatching(values3, noMatchPattern);
        assertThat(values3, Matchers.containsInAnyOrder("red", "green", "blue"));
    }
}
