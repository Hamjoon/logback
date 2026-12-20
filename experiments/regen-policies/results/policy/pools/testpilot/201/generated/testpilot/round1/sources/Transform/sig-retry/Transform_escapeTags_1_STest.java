package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_STest {

    @Test
    public void testEscapeTags() {
        // Normal case: both '<' and '>' are escaped
        String input1 = "a<b>c";
        String expected1 = "a&lt;b&gt;c";
        assertEquals(expected1, Transform.escapeTags(input1));

        // No tags present: should return the original string unchanged
        String input2 = "no tags here";
        assertEquals(input2, Transform.escapeTags(input2));

        // Empty string: should return empty string
        String input3 = "";
        assertEquals("", Transform.escapeTags(input3));

        // Null input: should return null (as per implementation contract)
        assertNull(Transform.escapeTags((String) null));
    }
}
