package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_equals_3_STest {

    @Test
    public void testEquals() {
        // two nodes with identical state – should be equal
        FormatInfo fi1 = new FormatInfo(1, 5);
        FormattingNode node1 = new FormattingNode(0, 'c'); // the first argument is an unused placeholder in this API
        node1.setFormatInfo(fi1);

        FormatInfo fi2 = new FormatInfo(1, 5);
        FormattingNode node2 = new FormattingNode(0, 'c');
        node2.setFormatInfo(fi2);

        assertTrue("Nodes with same state should be equal", node1.equals(node2));
        assertTrue("Symmetry of equals", node2.equals(node1));
        assertEquals("Hash codes must be equal for equal objects", node1.hashCode(), node2.hashCode());

        // different conversion character – must not be equal
        FormattingNode nodeDiffChar = new FormattingNode(0, 'd');
        nodeDiffChar.setFormatInfo(fi2);
        assertFalse("Nodes with different conversion char should not be equal", node1.equals(nodeDiffChar));

        // different FormatInfo – must not be equal
        FormatInfo fi3 = new FormatInfo(2, 5);
        FormattingNode nodeDiffFormat = new FormattingNode(0, 'c');
        nodeDiffFormat.setFormatInfo(fi3);
        assertFalse("Nodes with different FormatInfo should not be equal", node1.equals(nodeDiffFormat));

        // comparison with null and unrelated type – must be false
        assertFalse("Node should not be equal to null", node1.equals(null));
        assertFalse("Node should not be equal to an unrelated type", node1.equals("some string"));
    }
}
