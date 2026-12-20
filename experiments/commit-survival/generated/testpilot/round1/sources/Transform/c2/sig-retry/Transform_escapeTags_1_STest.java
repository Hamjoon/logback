package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_STest {

    @Test
    public void testEscapeTags() {
        // Normal case: both opening and closing tags are escaped
        String input1 = "a<b>c";
        String expected1 = "a&lt;b&gt;c";
        assertEquals(expected1, Transform.escapeTags(input1));

        // String without any tag characters should be returned unchanged
        String input2 = "plain text";
        assertEquals(input2, Transform.escapeTags(input2));

        // Multiple tag characters in the same string
        String input3 = "<tag1><tag2>";
        String expected3 = "&lt;tag1&gt;&lt;tag2&gt;";
        assertEquals(expected3, Transform.escapeTags(input3));

        // Null input should safely return null – cast to String to avoid overload ambiguity
        assertNull(Transform.escapeTags((String) null));
    }
}
