package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_toString_12_STest {

    @Test
    public void testToString() {
        // Arrange: create a FormatInfo with known state
        FormatInfo formatInfo = new FormatInfo(5, 10, true);

        // Act: obtain its string representation
        String result = formatInfo.toString();

        // Assert: the result should contain the class name and the field values
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("FormatInfo"),
                Matchers.containsString("5"),
                Matchers.containsString("10"),
                Matchers.containsString("true")
        ));
    }
}
