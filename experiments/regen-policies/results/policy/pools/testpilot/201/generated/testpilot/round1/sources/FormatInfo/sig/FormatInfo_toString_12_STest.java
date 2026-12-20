package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_toString_12_STest {

    @Test
    public void testToString() {
        // Create a FormatInfo instance with known values.
        FormatInfo formatInfo = new FormatInfo(5, 10, true);
        String result = formatInfo.toString();

        // Verify that the string representation contains the class name and the field values.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("FormatInfo"),
                Matchers.containsString("5"),
                Matchers.containsString("10"),
                Matchers.containsString("true")
        ));
    }
}
