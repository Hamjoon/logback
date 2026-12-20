package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBDTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("", sb.toString());

        // 2. string without CDATA end marker should be appended unchanged
        sb.setLength(0);
        String noCdata = "Just a normal string";
        Transform.appendEscapingCDATA(sb, noCdata);
        assertEquals(noCdata, sb.toString());

        // 3. single embedded CDATA end should be escaped
        sb.setLength(0);
        String single = "Start]]>End";
        Transform.appendEscapingCDATA(sb, single);
        String expectedSingle = "Start" + Transform.CDATA_EMBEDED_END + "End";
        assertEquals(expectedSingle, sb.toString());

        // 4. multiple embedded CDATA ends should all be escaped
        sb.setLength(0);
        String multiple = "a]]>b]]>c";
        Transform.appendEscapingCDATA(sb, multiple);
        String expectedMultiple = "a" + Transform.CDATA_EMBEDED_END
                                + "b" + Transform.CDATA_EMBEDED_END
                                + "c";
        assertEquals(expectedMultiple, sb.toString());
    }
}
