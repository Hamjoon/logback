package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // create a FormattingNode with no FormatInfo (null)
        FormattingNode node = new FormattingNode(0);
        int hashWithoutFormatInfo = node.hashCode();

        // set a non‑null FormatInfo
        // Use the constructor that actually exists in Logback (min, max, leftPad, leftAlign)
        FormatInfo fmt = new FormatInfo(1, 2, false, false);
        node.setFormatInfo(fmt);
        int hashWithFormatInfo = node.hashCode();

        // the hash code must change when a FormatInfo is added
        assertNotEquals(
                "hashCode should differ after setting FormatInfo",
                hashWithoutFormatInfo,
                hashWithFormatInfo
        );

        // compute the expected hash code according to the implementation:
        // result = super.hashCode(); result = 31 * result + formatInfo.hashCode();
        int expected = 31 * hashWithoutFormatInfo + fmt.hashCode();
        assertEquals(
                "hashCode should follow the contract defined in FormattingNode#hashCode()",
                expected,
                hashWithFormatInfo
        );
    }
}
