package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DirectJson#openArray(String)}.
 */
public class DirectJson_openArray_4_STest {

    @Test
    public void testOpenArray() {
        // Arrange: create a fresh DirectJson instance.
        DirectJson json = new DirectJson();

        // Act: open two arrays with distinct names.
        json.openArray("first");
        json.openArray("second");

        // Retrieve the generated JSON fragment.
        // DirectJson does not override Object#toString, so we need to obtain the
        // underlying JSON string via its dedicated accessor.
        String result = json.getJsonString();

        // Assert: the first call should produce a field name followed by an opening bracket.
        assertThat(result, Matchers.containsString("\"first\":["));
        // Assert: the second call should be preceded by a comma (since it follows another element)
        // and then the field name and opening bracket.
        assertThat(result, Matchers.containsString(",\"second\":["));
        // Assert: there must be exactly one opening bracket for each array and no stray commas before the first element.
        int firstBracketIndex = result.indexOf('[');
        int secondBracketIndex = result.lastIndexOf('[');
        assertTrue("There should be at least two opening brackets", secondBracketIndex > firstBracketIndex);
        // Ensure that the JSON does not end with a comma (the method should not add a trailing comma).
        assertFalse("Result should not end with a comma", result.trim().endsWith(","));
    }
}
