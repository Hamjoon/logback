package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_STest {

    @Test
    public void testEscapeTags() {
        // Normal case with tags and an ampersand
        String input = "Hello <world> & everyone";
        String expected = "Hello &lt;world&gt; &amp; everyone";
        StringBuffer sb = new StringBuffer(input);
        String result = Transform.escapeTags(sb);
        assertEquals("Tags and ampersand should be escaped", expected, result);

        // Empty buffer should yield an empty string
        StringBuffer empty = new StringBuffer();
        String emptyResult = Transform.escapeTags(empty);
        assertEquals("Empty buffer should return empty string", "", emptyResult);
    }
}
