package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isUnicodeCase_11_SBTest {

    @Test
    public void testIsUnicodeCase() {
        Matcher matcher = new Matcher();

        // By default the unicodeCase flag should be false
        assertFalse("Default unicodeCase should be false", matcher.isUnicodeCase());

        // After setting it to true, the getter must reflect the change
        matcher.setUnicodeCase(true);
        assertTrue("unicodeCase should be true after setting true", matcher.isUnicodeCase());

        // Setting it back to false must be reflected as well
        matcher.setUnicodeCase(false);
        assertFalse("unicodeCase should be false after setting false", matcher.isUnicodeCase());
    }
}
