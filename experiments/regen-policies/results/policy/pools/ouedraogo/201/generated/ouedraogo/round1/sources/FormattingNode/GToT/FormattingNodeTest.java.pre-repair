package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private FormattingNode createNode(int type) {
        return new FormattingNode(type);
    }

    private FormattingNode createNode(int type, Object value) {
        return new FormattingNode(type, value);
    }

    private FormatInfo createFormatInfo(int min, int max) {
        return new FormatInfo(min, max);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getFormatInfo / setFormatInfo                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFormatInfo_NonNull() {
        FormattingNode node = createNode(10);
        FormatInfo fi = createFormatInfo(1, 5);
        node.setFormatInfo(fi);
        assertSame("The getter should return the exact instance set via setter", fi, node.getFormatInfo());
    }

    @Test
    public void testSetAndGetFormatInfo_Null() {
        FormattingNode node = createNode(20);
        node.setFormatInfo(null);
        assertNull("Getter should return null when setter was given null", node.getFormatInfo());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for equals                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_SameInstance() {
        FormattingNode node = createNode(1);
        assertTrue("An object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEquals_Null() {
        FormattingNode node = createNode(1);
        assertFalse("Node must not be equal to null", node.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        FormattingNode node = createNode(1);
        String other = "I am not a node";
        assertFalse("Node must not be equal to an object of another class", node.equals(other));
    }

    @Test
    public void testEquals_DifferentSuperProperties() {
        // Different type
        FormattingNode nodeA = createNode(1);
        FormattingNode nodeB = createNode(2);
        assertFalse("Nodes with different type (super property) must not be equal", nodeA.equals(nodeB));

        // Same type, different value
        FormattingNode nodeC = createNode(1, "value1");
        FormattingNode nodeD = createNode(1, "value2");
        assertFalse("Nodes with same type but different value must not be equal", nodeC.equals(nodeD));
    }

    @Test
    public void testEquals_BothFormatInfoNull() {
        FormattingNode nodeA = createNode(5);
        FormattingNode nodeB = createNode(5);
        // both formatInfo are null by default
        assertTrue("Nodes with identical super state and both null formatInfo must be equal", nodeA.equals(nodeB));
    }

    @Test
    public void testEquals_OneFormatInfoNull() {
        FormattingNode nodeA = createNode(5);
        FormattingNode nodeB = createNode(5);
        nodeB.setFormatInfo(createFormatInfo(1, 2));

        assertFalse("If one node has a non‑null formatInfo and the other null, they must not be equal", nodeA.equals(nodeB));
        assertFalse("Equality must be symmetric", nodeB.equals(nodeA));
    }

    @Test
    public void testEquals_DifferentFormatInfo() {
        FormattingNode nodeA = createNode(5);
        FormattingNode nodeB = createNode(5);
        nodeA.setFormatInfo(createFormatInfo(1, 2));
        nodeB.setFormatInfo(createFormatInfo(3, 4));

        assertFalse("Nodes with different formatInfo must not be equal", nodeA.equals(nodeB));
    }

    @Test
    public void testEquals_SameFormatInfo() {
        FormattingNode nodeA = createNode(5, "same");
        FormattingNode nodeB = createNode(5, "same");
        FormatInfo fi = createFormatInfo(10, 20);
        nodeA.setFormatInfo(fi);
        nodeB.setFormatInfo(new FormatInfo(10, 20)); // equal but different instance

        assertTrue("Nodes with identical super state and equal formatInfo must be equal", nodeA.equals(nodeB));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for hashCode                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_ConsistencyWithEquals_NullFormatInfo() {
        FormattingNode nodeA = createNode(7);
        FormattingNode nodeB = createNode(7);
        // Both have null formatInfo and identical super state
        assertTrue(nodeA.equals(nodeB));
        assertEquals("Equal objects must have the same hashCode", nodeA.hashCode(), nodeB.hashCode());
    }

    @Test
    public void testHashCode_ConsistencyWithEquals_NonNullFormatInfo() {
        FormattingNode nodeA = createNode(8, "val");
        FormattingNode nodeB = createNode(8, "val");
        FormatInfo fi = createFormatInfo(2, 9);
        nodeA.setFormatInfo(fi);
        nodeB.setFormatInfo(new FormatInfo(2, 9)); // equals fi

        assertTrue(nodeA.equals(nodeB));
        assertEquals("Equal objects must have the same hashCode", nodeA.hashCode(), nodeB.hashCode());
    }

    @Test
    public void testHashCode_DifferentWhenNotEqual() {
        FormattingNode nodeA = createNode(9);
        FormattingNode nodeB = createNode(9);
        nodeB.setFormatInfo(createFormatInfo(0, 1));

        // They are not equal, hashCodes may differ (not required but highly likely)
        assertFalse(nodeA.equals(nodeB));
        assertNotEquals("Unequal objects are expected to have different hashCodes", nodeA.hashCode(), nodeB.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge case: FormatInfo created via valueOf (parsing)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetFormatInfo_WithValueOf() {
        FormattingNode node = createNode(3);
        FormatInfo fi = FormatInfo.valueOf("2,5"); // min=2, max=5 according to Logback's pattern
        node.setFormatInfo(fi);
        assertEquals("Getter should return the FormatInfo created via valueOf", fi, node.getFormatInfo());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFormatInfoValueOf_InvalidString() {
        // This should throw IllegalArgumentException per FormatInfo.valueOf contract
        FormatInfo.valueOf("invalid");
    }
}
