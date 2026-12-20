package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* ----------------------------------------------------------------------
     *  Public method list extracted from FormattingNode
     * ----------------------------------------------------------------------
     *  public FormatInfo getFormatInfo()
     *  public void setFormatInfo(FormatInfo formatInfo)
     *  public boolean equals(Object o)
     *  public int hashCode()
     * ---------------------------------------------------------------------- */

    /**
     * Basic test for getter and setter of the {@code formatInfo} field.
     */
    @Test
    public void testGetSetFormatInfo() {
        FormattingNode node = new FormattingNode(10);
        // initially null
        assertNull(node.getFormatInfo());

        FormatInfo fi = new FormatInfo(2, 5);
        node.setFormatInfo(fi);
        assertSame(fi, node.getFormatInfo());

        // reset to null
        node.setFormatInfo(null);
        assertNull(node.getFormatInfo());
    }

    /**
     * Verify that a node is equal to itself (reflexivity).
     */
    @Test
    public void testEqualsSelf() {
        FormattingNode node = new FormattingNode(1, "value");
        node.setFormatInfo(new FormatInfo(1, 3));
        assertTrue(node.equals(node));
    }

    /**
     * Verify that a node is not equal to {@code null}.
     */
    @Test
    public void testEqualsNull() {
        FormattingNode node = new FormattingNode(1);
        assertFalse(node.equals(null));
    }

    /**
     * Verify that a node is not equal to an object of a different class.
     */
    @Test
    public void testEqualsDifferentClass() {
        FormattingNode node = new FormattingNode(1);
        Node other = new Node(1); // plain Node, same type but different class
        assertFalse(node.equals(other));
        assertFalse(node.equals("some string"));
    }

    /**
     * Verify that {@code equals} respects the super class implementation.
     * Two FormattingNode objects with different *type* (or *value*) must not be equal,
     * even if their {@code FormatInfo} objects are identical.
     */
    @Test
    public void testEqualsDifferentSuperState() {
        FormattingNode nodeA = new FormattingNode(1, "A");
        FormattingNode nodeB = new FormattingNode(2, "A"); // different type
        FormatInfo fi = new FormatInfo(0, 10);
        nodeA.setFormatInfo(fi);
        nodeB.setFormatInfo(fi);
        assertFalse(nodeA.equals(nodeB));
    }

    /**
     * Two nodes with the same super state (type & value) and equal {@code FormatInfo}
     * instances must be equal.
     */
    @Test
    public void testEqualsSameSuperAndSameFormatInfo() {
        FormattingNode nodeA = new FormattingNode(3, "same");
        FormattingNode nodeB = new FormattingNode(3, "same");
        FormatInfo fiA = new FormatInfo(1, 4);
        FormatInfo fiB = new FormatInfo(1, 4); // different instance but equal content
        nodeA.setFormatInfo(fiA);
        nodeB.setFormatInfo(fiB);
        assertTrue(nodeA.equals(nodeB));
        assertTrue(nodeB.equals(nodeA));
    }

    /**
     * Both nodes have {@code null} formatInfo – they should be equal if the super
     * state matches.
     */
    @Test
    public void testEqualsBothNullFormatInfo() {
        FormattingNode nodeA = new FormattingNode(5, "value");
        FormattingNode nodeB = new FormattingNode(5, "value");
        // leave formatInfo as null
        assertTrue(nodeA.equals(nodeB));
    }

    /**
     * One node has a non‑null {@code FormatInfo} while the other has {@code null}.
     * Equality must be {@code false}.
     */
    @Test
    public void testEqualsOneNullFormatInfo() {
        FormattingNode nodeA = new FormattingNode(6, "val");
        FormattingNode nodeB = new FormattingNode(6, "val");
        nodeA.setFormatInfo(new FormatInfo(2, 8));
        // nodeB.formatInfo stays null
        assertFalse(nodeA.equals(nodeB));
        assertFalse(nodeB.equals(nodeA));
    }

    /**
     * Verify that two equal nodes produce the same hash code.
     */
    @Test
    public void testHashCodeEqualityConsistency() {
        FormattingNode nodeA = new FormattingNode(7, "hash");
        FormattingNode nodeB = new FormattingNode(7, "hash");
        FormatInfo fi = new FormatInfo(0, 0, true, false);
        nodeA.setFormatInfo(fi);
        nodeB.setFormatInfo(new FormatInfo(0, 0, true, false)); // equal content
        assertTrue(nodeA.equals(nodeB));
        assertEquals(nodeA.hashCode(), nodeB.hashCode());
    }

    /**
     * Nodes that differ in their {@code FormatInfo} should (normally) have different
     * hash codes. While hash collisions are possible, using distinct values makes
     * a collision highly unlikely for this simple class.
     */
    @Test
    public void testHashCodeDifference() {
        FormattingNode nodeA = new FormattingNode(8, "hash");
        FormattingNode nodeB = new FormattingNode(8, "hash");
        nodeA.setFormatInfo(new FormatInfo(1, 2));
        nodeB.setFormatInfo(new FormatInfo(3, 4));
        assertFalse(nodeA.equals(nodeB));
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode());
    }

    /**
     * Edge case: use a {@code FormatInfo} created via the {@code valueOf} factory
     * method with a valid string, then verify that it participates correctly in
     * equality and hash code calculations.
     */
    @Test
    public void testFormatInfoFromValueOf() {
        FormattingNode nodeA = new FormattingNode(9, "factory");
        FormattingNode nodeB = new FormattingNode(9, "factory");
        FormatInfo fi = FormatInfo.valueOf("1:5"); // min=1, max=5
        nodeA.setFormatInfo(fi);
        nodeB.setFormatInfo(FormatInfo.valueOf("1:5"));
        assertTrue(nodeA.equals(nodeB));
        assertEquals(nodeA.hashCode(), nodeB.hashCode());
    }

    /**
     * Verify that an illegal format string throws the expected exception.
     * This test does not involve {@code FormattingNode} directly but ensures that
     * the only way to obtain a malformed {@code FormatInfo} (via valueOf) is
     * correctly guarded – useful for callers of {@code setFormatInfo}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testFormatInfoValueOfInvalidString() {
        FormatInfo.valueOf("invalid"); // should raise IllegalArgumentException
    }
}
