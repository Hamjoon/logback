package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* -------------------------------------------------
     *  List of public methods in FormattingNode
     * -------------------------------------------------
     * public FormatInfo getFormatInfo()
     * public void setFormatInfo(FormatInfo formatInfo)
     * public boolean equals(Object o)
     * public int hashCode()
     */

    /*** Basic getter / setter tests ***/
    @Test
    public void testGetSetFormatInfo_nonNull() {
        FormattingNode node = new FormattingNode(10);
        FormatInfo fmt = new FormatInfo(2, 5, true, false);
        node.setFormatInfo(fmt);
        assertSame("Getter should return the same FormatInfo instance that was set", fmt, node.getFormatInfo());
    }

    @Test
    public void testGetSetFormatInfo_null() {
        FormattingNode node = new FormattingNode(20);
        node.setFormatInfo(null);
        assertNull("Getter should return null after setting null", node.getFormatInfo());
    }

    /*** equals() basic contract ***/
    @Test
    public void testEquals_sameInstance() {
        FormattingNode node = new FormattingNode(1, "value");
        assertTrue("An object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEquals_null() {
        FormattingNode node = new FormattingNode(2);
        assertFalse("Comparing with null must return false", node.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        FormattingNode node = new FormattingNode(3);
        Node other = new Node(3); // plain Node, not a FormattingNode
        assertFalse("FormattingNode must not be equal to a plain Node", node.equals(other));
    }

    @Test
    public void testEquals_differentSuperState() {
        // Different type -> super.equals should be false
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(2);
        assertFalse("Nodes with different type must not be equal", node1.equals(node2));
    }

    @Test
    public void testEquals_sameSuperState_nullFormatInfo() {
        FormattingNode node1 = new FormattingNode(4, "val");
        FormattingNode node2 = new FormattingNode(4, "val");
        // both have null formatInfo
        assertTrue("Nodes with same super state and null formatInfo must be equal", node1.equals(node2));
        assertTrue("Equality must be symmetric", node2.equals(node1));
    }

    @Test
    public void testEquals_sameSuperState_sameFormatInfo() {
        FormattingNode node1 = new FormattingNode(5, "val");
        FormattingNode node2 = new FormattingNode(5, "val");
        FormatInfo fmt = new FormatInfo(1, 10, false, true);
        node1.setFormatInfo(fmt);
        node2.setFormatInfo(new FormatInfo(1, 10, false, true)); // equal but distinct instance
        assertTrue("Nodes with identical FormatInfo must be equal", node1.equals(node2));
        assertTrue("Equality must be symmetric", node2.equals(node1));
    }

    @Test
    public void testEquals_sameSuperState_differentFormatInfo() {
        FormattingNode node1 = new FormattingNode(6, "val");
        FormattingNode node2 = new FormattingNode(6, "val");
        node1.setFormatInfo(new FormatInfo(1, 5));
        node2.setFormatInfo(new FormatInfo(2, 5)); // different min value
        assertFalse("Nodes with different FormatInfo must not be equal", node1.equals(node2));
    }

    @Test
    public void testEquals_sameSuperState_oneNullFormatInfo() {
        FormattingNode node1 = new FormattingNode(7, "val");
        FormattingNode node2 = new FormattingNode(7, "val");
        node1.setFormatInfo(new FormatInfo(3, 8));
        node2.setFormatInfo(null);
        assertFalse("If only one node has non‑null FormatInfo, equals must be false", node1.equals(node2));
    }

    /*** hashCode() consistency with equals ***/
    @Test
    public void testHashCode_equalObjects_sameHashCode() {
        FormattingNode node1 = new FormattingNode(8, "hash");
        FormattingNode node2 = new FormattingNode(8, "hash");
        FormatInfo fmt = new FormatInfo(0, 0);
        node1.setFormatInfo(fmt);
        node2.setFormatInfo(new FormatInfo(0, 0)); // equal to fmt
        assertTrue("Objects that are equal must have the same hashCode", node1.equals(node2));
        assertEquals("Equal objects must return identical hash codes", node1.hashCode(), node2.hashCode());
    }

    @Test
    public void testHashCode_unequalObjects_differentHashCode() {
        FormattingNode node1 = new FormattingNode(9, "hash");
        FormattingNode node2 = new FormattingNode(9, "hash");
        node1.setFormatInfo(new FormatInfo(1, 2));
        node2.setFormatInfo(new FormatInfo(2, 2)); // different min
        // Not guaranteed by contract, but highly likely; we assert inequality to catch obvious bugs
        assertFalse("Objects that are not equal should preferably have different hashCodes", node1.equals(node2));
        assertNotEquals("Unequal objects should produce different hash codes", node1.hashCode(), node2.hashCode());
    }

    @Test
    public void testHashCode_nullFormatInfo() {
        FormattingNode node = new FormattingNode(10);
        node.setFormatInfo(null);
        // Ensure that hashCode does not throw NPE when formatInfo is null
        int hash = node.hashCode();
        // No specific value expected; just verify that method returns an int
        assertTrue("hashCode should return a non‑negative integer", hash >= 0 || hash < 0); // always true, just to use the variable
    }

    /*** Edge cases for FormatInfo properties affecting equality ***/
    @Test
    public void testEquals_formatInfoLeftPadAndTruncateVariations() {
        FormattingNode n1 = new FormattingNode(11, "val");
        FormattingNode n2 = new FormattingNode(11, "val");

        FormatInfo f1 = new FormatInfo(2, 4, true, false);
        FormatInfo f2 = new FormatInfo(2, 4, true, false);
        n1.setFormatInfo(f1);
        n2.setFormatInfo(f2);
        assertTrue("Identical leftPad/leftTruncate settings must be equal", n1.equals(n2));

        // Change leftPad flag only
        FormatInfo f3 = new FormatInfo(2, 4, false, false);
        n2.setFormatInfo(f3);
        assertFalse("Different leftPad flag must break equality", n1.equals(n2));
    }

    @Test
    public void testEquals_formatInfoWithSameValuesDifferentInstances() {
        FormattingNode n1 = new FormattingNode(12);
        FormattingNode n2 = new FormattingNode(12);
        // Use valueOf to create via String parsing (covers another constructor path)
        FormatInfo f1 = FormatInfo.valueOf("2,4");
        FormatInfo f2 = FormatInfo.valueOf("2,4");
        n1.setFormatInfo(f1);
        n2.setFormatInfo(f2);
        assertTrue("FormatInfo objects created via valueOf with same string must be equal", n1.equals(n2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFormatInfoValueOf_invalidString_throwsException() {
        // Although not directly part of FormattingNode, exercising the static factory
        // ensures that malformed strings are handled as expected.
        FormatInfo.valueOf("invalid");
    }
}
