package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBDTest {

    // The literal value of Transform.CDATA_EMBEDED_END (private in Transform)
    private static final String CDATA_EMBEDED_END_LITERAL = "]]]]><![CDATA[>";

    @Test
    public void testAppendEscapingCDATA() {
        // 1. Null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("Builder should remain empty for null input", "", sb.toString());

        // 2. String without CDATA end marker should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "plain text");
        assertEquals("plain text", sb.toString());

        // 3. Single CDATA end marker should be escaped correctly
        sb.setLength(0);
        String single = "a]]>b";
        Transform.appendEscapingCDATA(sb, single);
        String expectedSingle = "a" + CDATA_EMBEDED_END_LITERAL + "b";
        assertEquals("Single CDATA end should be escaped", expectedSingle, sb.toString());

        // 4. Multiple CDATA end markers should all be escaped
        sb.setLength(0);
        String multiple = "x]]>y]]>z";
        Transform.appendEscapingCDATA(sb, multiple);
        String expectedMultiple = "x" + CDATA_EMBEDED_END_LITERAL
                                + "y" + CDATA_EMBEDED_END_LITERAL
                                + "z";
        assertEquals("All CDATA ends should be escaped", expectedMultiple, sb.toString());

        // 5. CDATA end at the very end of the string should be escaped and not cause an IndexOutOfBounds
        sb.setLength(0);
        String trailing = "end]]>";
        Transform.appendEscapingCDATA(sb, trailing);
        String expectedTrailing = "end" + CDATA_EMBEDED_END_LITERAL;
        assertEquals("Trailing CDATA end should be escaped", expectedTrailing, sb.toString());
    }
}
