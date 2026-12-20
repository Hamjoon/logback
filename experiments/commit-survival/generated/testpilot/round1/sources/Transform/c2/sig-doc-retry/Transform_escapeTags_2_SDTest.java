package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SDTest {

    @Test
    public void testEscapeTags() {
        // String containing several HTML‑like tags and an ampersand
        StringBuffer sb = new StringBuffer("<b>Hello</b> & <table>data</table>");
        String escaped = Transform.escapeTags(sb);
        // Transform.escapeTags also escapes '&' to '&amp;'
        assertEquals("&lt;b&gt;Hello&lt;/b&gt; &amp; &lt;table&gt;data&lt;/table&gt;", escaped);

        // Empty buffer should yield an empty string
        StringBuffer empty = new StringBuffer();
        assertEquals("", Transform.escapeTags(empty));

        // Buffer without any '<' or '>' characters must be returned unchanged
        StringBuffer plain = new StringBuffer("No tags here");
        assertEquals("No tags here", Transform.escapeTags(plain));
    }
}
