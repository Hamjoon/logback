package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getRegex_1_STest {

    @Test
    public void testGetRegex() {
        // Arrange: create a Matcher instance and configure its regex
        Matcher matcher = new Matcher();
        String expectedRegex = "abc.*\\d+";
        matcher.setRegex(expectedRegex);

        // Act: retrieve the regex via the getter
        String actualRegex = matcher.getRegex();

        // Assert: the getter should return the exact value that was set
        assertEquals("The regex returned by getRegex() should match the value set via setRegex()", 
                     expectedRegex, actualRegex);
    }
}
