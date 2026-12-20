package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FormatInfo#toString()}.
 */
public class FormatInfo_toString_12_STest {

    @Test
    public void testToString() {
        // default instance
        FormatInfo defaultInfo = new FormatInfo();
        String defaultStr = defaultInfo.toString();

        // the string should contain the three property names and their values
        assertThat(defaultStr, Matchers.allOf(
                Matchers.containsString("min="),
                Matchers.containsString("max="),
                Matchers.containsString("leftAlign=")));

        // custom instance with explicit values
        // Use the four‑argument constructor (min, max, leftAlign, truncation)
        FormatInfo customInfo = new FormatInfo(5, 10, true, false);
        String customStr = customInfo.toString();

        // verify that the custom values appear in the string representation
        assertThat(customStr, Matchers.containsString("min=5"));
        assertThat(customStr, Matchers.containsString("max=10"));
        assertThat(customStr, Matchers.containsString("leftAlign=true"));
    }
}
