package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Transform#escapeTags(StringBuffer)}.
 */
public class Transform_escapeTags_2_STest {

    @Test
    public void testEscapeTags() {
        // Input containing characters that should be escaped and characters that should stay unchanged
        String original = "a<b>c</b>d & e";
        StringBuffer buf = new StringBuffer(original);

        // Call the method under test
        String escaped = Transform.escapeTags(buf);

        // Expected result: '<' -> "&lt;", '>' -> "&gt;", '&' -> "&amp;", other characters unchanged
        String expected = "a&lt;b&gt;c&lt;/b&gt;d &amp; e";

        // Verify the returned string matches the expectation
        assertThat("The escaped string should replace '<', '>' and '&' with their HTML entities",
                escaped, Matchers.equalTo(expected));

        // Verify that the original StringBuffer has not been altered by the method
        assertThat("The original StringBuffer should remain unchanged",
                buf.toString(), Matchers.equalTo(original));
    }
}
