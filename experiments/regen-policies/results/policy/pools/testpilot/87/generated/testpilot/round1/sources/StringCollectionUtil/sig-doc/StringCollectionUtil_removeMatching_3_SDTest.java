package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class StringCollectionUtil_removeMatching_3_SDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a collection containing strings that should match and not match the patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "foobar",   // matches both patterns
                "foo123",   // matches "foo.*"
                "123bar",   // matches ".*bar"
                "baz",      // matches none
                "qux"       // matches none
        ));

        String[] patterns = new String[] { "foo.*", ".*bar" };

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the non‑matching elements should remain, order preserved
        List<String> expected = Arrays.asList("baz", "qux");
        assertEquals("The collection should contain only non‑matching elements", expected, values);
    }
}
