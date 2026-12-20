package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_equals_3_STest {

    @Test
    public void testEquals() {
        // two nodes with identical state – should be equal
        FormatInfo fi1 = new FormatInfo(1, 5, false);
        FormattingNode node1 = new FormattingNode(fi1, 'c');
        node1.setLiteral("literal");

        FormatInfo fi2 = new FormatInfo(1, 5, false);
        FormattingNode node2 = new FormattingNode(fi2, 'c');
        node2.setLiteral("literal");

        assertTrue("Nodes with same state should be equal", node1.equals(node2));
        assertTrue("Symmetry of equals", node2.equals(node1));
        assertEquals("Hash codes must be equal for equal objects", node1.hashCode(), node2.hashCode());

        // different conversion character – must not be equal
        FormattingNode nodeDiffChar = new FormattingNode(fi2, 'd');
        nodeDiffChar.setLiteral("literal");
        assertFalse("Nodes with different conversion char should not be equal", node1.equals(nodeDiffChar));

        // different literal – must not be equal
        FormattingNode nodeDiffLiteral = new FormattingNode(fi2, 'c');
        nodeDiffLiteral.setLiteral("other");
        assertFalse("Nodes with different literal should not be equal", node1.equals(nodeDiffLiteral));

        // different FormatInfo – must not be equal
        FormatInfo fi3 = new FormatInfo(2, 5, false);
        FormattingNode nodeDiffFormat = new FormattingNode(fi3, 'c');
        nodeDiffFormat.setLiteral("literal");
        assertFalse("Nodes with different FormatInfo should not be equal", node1.equals(nodeDiffFormat));

        // comparison with null and unrelated type – must be false
        assertFalse("Node should not be equal to null", node1.equals(null));
        assertFalse("Node should not be equal to an unrelated type", node1.equals("some string"));
    }
}
