package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SimpleKeywordNode_getOptions_1_SBTest {

    @Test
    public void testGetOptions() {
        // ----- scenario 1: non‑null option list -----
        List<String> expectedOptions = new ArrayList<>(Arrays.asList("opt1", "opt2"));
        SimpleKeywordNode nodeWithOptions = new SimpleKeywordNode(0, "keyword", expectedOptions);

        List<String> actualOptions = nodeWithOptions.getOptions();

        assertNotNull("Options list should not be null", actualOptions);
        assertEquals("Options list size should match", expectedOptions.size(), actualOptions.size());
        // verify the content and order
        assertThat("Options list content", actualOptions, Matchers.contains("opt1", "opt2"));

        // ----- scenario 2: null option list -----
        SimpleKeywordNode nodeWithNull = new SimpleKeywordNode(0, "keyword", null);
        assertNull("Options list should be null when constructed with null", nodeWithNull.getOptions());
    }
}
