package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBDTest {

    @Test
    public void testEscapeTags() {
        // null input should be returned as null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged (same instance)
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));

        // string without any unsafe XML characters should be returned unchanged (same instance)
        String safe = "Hello World!";
        assertSame(safe, Transform.escapeTags(safe));

        // simple tag should be escaped
        String withTag = "<b>bold</b>";
        String expectedEscaped = "&lt;b&gt;bold&lt;/b&gt;";
        assertEquals(expectedEscaped, Transform.escapeTags(withTag));

        // mixed safe and unsafe characters
        String mixed = "a<b>c";
        assertEquals("a&lt;b&gt;c", Transform.escapeTags(mixed));

        // multiple tags and other characters
        String complex = "<table><tr><td>Data</td></tr></table>";
        String expectedComplex = "&lt;table&gt;&lt;tr&gt;&lt;td&gt;Data&lt;/td&gt;&lt;/tr&gt;&lt;/table&gt;";
        assertEquals(expectedComplex, Transform.escapeTags(complex));

        // ensure that already escaped entities are not double‑escaped
        String alreadyEscaped = "&lt;already&gt;";
        assertEquals(alreadyEscaped, Transform.escapeTags(alreadyEscaped));
    }
}
