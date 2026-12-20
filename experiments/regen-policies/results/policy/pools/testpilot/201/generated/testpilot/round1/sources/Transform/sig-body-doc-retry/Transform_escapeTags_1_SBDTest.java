package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBDTest {

    @Test
    public void testEscapeTags() {
        // null input should be returned as null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without any unsafe XML characters should be returned unchanged
        String plain = "Just a normal sentence.";
        assertSame(plain, Transform.escapeTags(plain));

        // simple tag should be escaped
        String withTag = "<b>bold</b>";
        String expectedTagEscaped = "&lt;b&gt;bold&lt;/b&gt;";
        assertEquals(expectedTagEscaped, Transform.escapeTags(withTag));

        // string containing both tags and an ampersand should have all unsafe chars escaped
        String complex = "Use <i>italics</i> & <b>bold</b>!";
        String expectedComplex = "Use &lt;i&gt;italics&lt;/i&gt; &amp; &lt;b&gt;bold&lt;/b&gt;!";
        assertEquals(expectedComplex, Transform.escapeTags(complex));

        // string that already contains escaped entities should not be double‑escaped
        String alreadyEscaped = "&lt;already&gt;";
        String expectedAlreadyEscaped = "&amp;lt;already&amp;gt;";
        // The method does not recognise existing entities, it simply escapes the raw characters,
        // so the expected result is double‑escaped.
        assertEquals(expectedAlreadyEscaped, Transform.escapeTags(alreadyEscaped));
    }
}
