package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    @Test
    public void testConstructionWithTypeOnly() {
        FormattingNode node = new FormattingNode(10);
        assertEquals(10, node.getType());
        assertNull(node.getValue());
        assertNull(node.getFormatInfo());
    }

    @Test
    public void testConstructionWithTypeAndValue() {
        String value = "sampleValue";
        FormattingNode node = new FormattingNode(20, value);
        assertEquals(20, node.getType());
        assertEquals(value, node.getValue());
        assertNull(node.getFormatInfo());
    }

    @Test
    public void testSetAndGetFormatInfo() {
        FormattingNode node = new FormattingNode(1);
        FormatInfo fmt = new FormatInfo(5, 10, true, false);
        node.setFormatInfo(fmt);
        assertSame(fmt, node.getFormatInfo());

        // modify the FormatInfo after setting, ensure getter reflects change
        fmt.setMin(7);
        assertEquals(7, node.getFormatInfo().getMin());
    }

    @Test
    public void testEqualsReflexiveAndNull() {
        FormattingNode node = new FormattingNode(3, "val");
        node.setFormatInfo(new FormatInfo(1, 2));
        assertTrue(node.equals(node)); // reflexive
        assertFalse(node.equals(null)); // null comparison
    }

    @Test
    public void testEqualsDifferentClass() {
        FormattingNode node = new FormattingNode(4);
        Node other = new Node(4);
        assertFalse(node.equals(other));
    }

    @Test
    public void testEqualsDifferentSuperProperties() {
        FormattingNode node1 = new FormattingNode(5, "A");
        FormattingNode node2 = new FormattingNode(6, "A"); // different type
        FormattingNode node3 = new FormattingNode(5, "B"); // different value

        assertFalse(node1.equals(node2));
        assertFalse(node1.equals(node3));
    }

    @Test
    public void testEqualsBothFormatInfoNull() {
        FormattingNode n1 = new FormattingNode(7, "x");
        FormattingNode n2 = new FormattingNode(7, "x");
        // both have null formatInfo
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));
    }

    @Test
    public void testEqualsSameSuperDifferentFormatInfo() {
        FormattingNode n1 = new FormattingNode(8, "y");
        FormattingNode n2 = new FormattingNode(8, "y");

        n1.setFormatInfo(new FormatInfo(1, 5));
        n2.setFormatInfo(new FormatInfo(2, 5)); // different min

        assertFalse(n1.equals(n2));
        assertFalse(n2.equals(n1));
    }

    @Test
    public void testEqualsIdenticalFormatInfo() {
        FormattingNode n1 = new FormattingNode(9, "z");
        FormattingNode n2 = new FormattingNode(9, "z");

        FormatInfo fmt = new FormatInfo(3, 8, false, true);
        n1.setFormatInfo(fmt);
        n2.setFormatInfo(new FormatInfo(3, 8, false, true)); // equal but distinct instance

        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        FormattingNode a = new FormattingNode(11, "hash");
        FormattingNode b = new FormattingNode(11, "hash");

        // both without formatInfo
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // add same formatInfo
        FormatInfo fmt = new FormatInfo(2, 6);
        a.setFormatInfo(fmt);
        b.setFormatInfo(new FormatInfo(2, 6));
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change formatInfo on one node
        b.setFormatInfo(new FormatInfo(3, 6));
        assertNotEquals(a, b);
        // hashCodes may differ; we assert they are not equal in this concrete implementation
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenFormatInfoChanges() {
        FormattingNode node = new FormattingNode(12);
        int hashWithoutFormatInfo = node.hashCode();

        FormatInfo fmt = new FormatInfo(0, 0);
        node.setFormatInfo(fmt);
        int hashWithFormatInfo = node.hashCode();

        assertNotEquals(hashWithoutFormatInfo, hashWithFormatInfo);
    }
}
