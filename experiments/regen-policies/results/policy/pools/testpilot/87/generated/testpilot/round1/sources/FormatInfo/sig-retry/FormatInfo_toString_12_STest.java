package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_toString_12_STest {

    @Test
    public void testToString() {
        // Arrange: create a FormatInfo with known state.
        // The 4‑argument constructor is (int min, int max, boolean leftPad, boolean truncate)
        FormatInfo formatInfo = new FormatInfo(5, 10, true, false);

        // Act: obtain its string representation.
        String result = formatInfo.toString();

        // Assert: the result should contain the class name and the field values.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("FormatInfo"),
                Matchers.containsString("5"),
                Matchers.containsString("10"),
                Matchers.containsString("true"),
                Matchers.containsString("false")
        ));
    }
}
