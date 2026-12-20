package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_equals_3_STest {

    @Test
    public void testEquals() {
        // identical format info and options
        FormatInfo fi1 = new FormatInfo(1, 2, 3);
        FormatInfo fi2 = new FormatInfo(1, 2, 3);
        String[] opts = new String[] { "opt1", "opt2" };

        FormattingNode node1 = new FormattingNode(0, 0, 0, fi1, 'c', opts);
        FormattingNode node2 = new FormattingNode(0, 0, 0, fi2, 'c', new String[] { "opt1", "opt2" });

        // equality with identical state
        assertTrue(node1.equals(node2));
        assertTrue(node2.equals(node1));

        // different conversion character
        FormattingNode nodeDiffChar = new FormattingNode(0, 0, 0, fi1, 'd', opts);
        assertFalse(node1.equals(nodeDiffChar));

        // different options array
        FormattingNode nodeDiffOpts = new FormattingNode(0, 0, 0, fi1, 'c', new String[] { "opt1" });
        assertFalse(node1.equals(nodeDiffOpts));

        // different format info
        FormatInfo fiDiff = new FormatInfo(9, 9, 9);
        FormattingNode nodeDiffInfo = new FormattingNode(0, 0, 0, fiDiff, 'c', opts);
        assertFalse(node1.equals(nodeDiffInfo));

        // comparison with null and unrelated type
        assertFalse(node1.equals(null));
        assertFalse(node1.equals("some string"));
    }
}
