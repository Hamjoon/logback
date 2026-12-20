package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* --------------------------------------------------------------
     *  Constructor / basic getters inherited from Node
     * -------------------------------------------------------------- */
    @Test
    public void testConstructorWithoutValue() {
        int type = 42;
        FormattingNode node = new FormattingNode(type);
        assertEquals("type should be stored", type, node.getType());
        assertNull("value should be null when not supplied", node.getValue());
        assertNull("formatInfo should be null initially", node.getFormatInfo());
    }

    @Test
    public void testConstructorWithValue() {
        int type = 7;
        String value = "sample";
        FormattingNode node = new FormattingNode(type, value);
        assertEquals("type should be stored", type, node.getType());
        assertEquals("value should be stored", value, node.getValue());
        assertNull("formatInfo should be null initially", node.getFormatInfo());
    }

    /* --------------------------------------------------------------
     *  setFormatInfo / getFormatInfo
     * -------------------------------------------------------------- */
    @Test
    public void testSetAndGetFormatInfo() {
        FormattingNode node = new FormattingNode(1);
        FormatInfo fmt = new FormatInfo(2, 5, true, false);
        node.setFormatInfo(fmt);
        assertSame("the same FormatInfo instance should be returned", fmt, node.getFormatInfo());
    }

    /* --------------------------------------------------------------
     *  equals() contract
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        FormattingNode node = new FormattingNode(3, "value");
        assertTrue("object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsNull() {
        FormattingNode node = new FormattingNode(3);
        assertFalse("object must not be equal to null", node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        FormattingNode node = new FormattingNode(3);
        Object other = new Object();
        assertFalse("different class should not be equal", node.equals(other));
    }

    @Test
    public void testEqualsSuperNotEqualDifferentType() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(2);
        assertFalse("different type should make super.equals false", node1.equals(node2));
    }

    @Test
    public void testEqualsSuperNotEqualDifferentValue() {
        FormattingNode node1 = new FormattingNode(1, "A");
        FormattingNode node2 = new FormattingNode(1, "B");
        assertFalse("different value should make super.equals false", node1.equals(node2));
    }

    @Test
    public void testEqualsBothFormatInfoNull() {
        FormattingNode node1 = new FormattingNode(5, "same");
        FormattingNode node2 = new FormattingNode(5, "same");
        // both have null formatInfo
        assertTrue("nodes with null formatInfo and same super state must be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsOneFormatInfoNull() {
        FormattingNode node1 = new FormattingNode(5, "same");
        FormattingNode node2 = new FormattingNode(5, "same");
        node1.setFormatInfo(new FormatInfo(1, 2));
        // node2.formatInfo stays null
        assertFalse("one null formatInfo should make nodes unequal", node1.equals(node2));
    }

    @Test
    public void testEqualsBothFormatInfoEqual() {
        FormattingNode node1 = new FormattingNode(5, "same");
        FormattingNode node2 = new FormattingNode(5, "same");
        FormatInfo fmt1 = new FormatInfo(3, 8, false, true);
        FormatInfo fmt2 = new FormatInfo(3, 8, false, true); // equal but distinct instance
        node1.setFormatInfo(fmt1);
        node2.setFormatInfo(fmt2);
        assertTrue("nodes with equal formatInfo must be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsBothFormatInfoDifferent() {
        FormattingNode node1 = new FormattingNode(5, "same");
        FormattingNode node2 = new FormattingNode(5, "same");
        node1.setFormatInfo(new FormatInfo(1, 2));
        node2.setFormatInfo(new FormatInfo(2, 3));
        assertFalse("nodes with different formatInfo must not be equal", node1.equals(node2));
    }

    /* --------------------------------------------------------------
     *  hashCode() consistency with equals()
     * -------------------------------------------------------------- */
    @Test
    public void testHashCodeEqualObjects() {
        FormattingNode node1 = new FormattingNode(9, "hash");
        FormattingNode node2 = new FormattingNode(9, "hash");
        // both without formatInfo
        assertEquals("hash codes must be equal when objects are equal (null formatInfo)",
                     node1.hashCode(), node2.hashCode());

        FormatInfo fmt = new FormatInfo(4, 7);
        node1.setFormatInfo(fmt);
        node2.setFormatInfo(new FormatInfo(4, 7)); // equal formatInfo
        assertEquals("hash codes must stay equal when formatInfo objects are equal",
                     node1.hashCode(), node2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenFormatInfoDiffers() {
        FormattingNode node1 = new FormattingNode(10, "hash");
        FormattingNode node2 = new FormattingNode(10, "hash");
        node1.setFormatInfo(new FormatInfo(1, 1));
        node2.setFormatInfo(new FormatInfo(2, 2));
        // Not guaranteed to be different by contract, but extremely likely for distinct state
        assertNotEquals("hash codes are expected to differ when formatInfo differs", node1.hashCode(), node2.hashCode());
    }

    /* --------------------------------------------------------------
     *  toString() inherited from Node – not required for coverage,
     *  but we can ensure it does not throw.
     * -------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrow() {
        FormattingNode node = new FormattingNode(11, "repr");
        // No assertion on content, just that the method executes
        assertNotNull("toString should return a non‑null string", node.toString());
    }
}
