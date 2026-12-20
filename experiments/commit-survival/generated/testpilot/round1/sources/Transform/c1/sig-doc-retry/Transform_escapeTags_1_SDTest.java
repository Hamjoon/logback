package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SDTest {

    @Test
    public void testEscapeTags() {
        // Normal string with characters that need escaping
        String input = "Hello <world> & 'test' \"quote\"";
        String expected = "Hello &lt;world&gt; &amp; &#39;test&#39; &quot;quote&quot;";
        assertEquals(expected, Transform.escapeTags(input));

        // String without any escapable characters should be unchanged
        String plain = "Just a plain string 12345!";
        assertEquals(plain, Transform.escapeTags(plain));

        // Null input should return null (no NPE)
        assertNull(Transform.escapeTags((String) null));
    }
}
