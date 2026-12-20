package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_toString_12_STest {

    @Test
    public void testToString() {
        // Arrange: create a FormatInfo with known state using the constructor
        FormatInfo formatInfo = new FormatInfo(5, 10, true);

        // Act: obtain its string representation
        String result = formatInfo.toString();

        // Assert: the representation must contain the class name and the set values
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("FormatInfo"),
                Matchers.containsString("min=5"),
                Matchers.containsString("max=10"),
                Matchers.containsString("leftAlign=true")
        ));
    }
}
