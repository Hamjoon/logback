package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* --------------------------------------------------------------------- *
     *  Basic construction and getters/setters
     * --------------------------------------------------------------------- */

    @Test
    public void constructorWithTypeOnly_setsTypeAndLeavesValueNull() {
        int type = 7;
        FormattingNode node = new FormattingNode(type);
        assertEquals("type should be stored", type, node.getType());
        assertNull("value should be null when not supplied", node.getValue());
        assertNull("formatInfo should be null by default", node.getFormatInfo());
    }

    @Test
    public void constructorWithTypeAndValue_storesBoth() {
        int type = 3;
        String value = "sample";
        FormattingNode node = new FormattingNode(type, value);
        assertEquals(type, node.getType());
        assertEquals(value, node.getValue());
        assertNull("formatInfo should still be null", node.getFormatInfo());
    }

    @Test
    public void setAndGetFormatInfo_roundTrip() {
        FormattingNode node = new FormattingNode(1);
        FormatInfo fmt = new FormatInfo(2, 5);
        node.setFormatInfo(fmt);
        assertSame("getter should return the same instance that was set", fmt, node.getFormatInfo());
    }

    /* --------------------------------------------------------------------- *
     *  equals() contract
     * --------------------------------------------------------------------- */

    @Test
    public void equals_isReflexive() {
        FormattingNode node = new FormattingNode(10, "value");
        node.setFormatInfo(new FormatInfo(1, 3));
        assertTrue(node.equals(node));
    }

    @Test
    public void equals_isSymmetric_andConsistent_whenSameSuperAndFormatInfo() {
        FormattingNode a = new FormattingNode(5, "x");
        FormattingNode b = new FormattingNode(5, "x");
        FormatInfo fmt = new FormatInfo(0, 0);
        a.setFormatInfo(fmt);
        b.setFormatInfo(new FormatInfo(0, 0)); // equal to fmt

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_returnsFalse_whenSuperPropertiesDiffer() {
        FormattingNode a = new FormattingNode(1, "a");
        FormattingNode b = new FormattingNode(2, "a"); // different type
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_returnsFalse_whenOtherIsNotFormattingNode() {
        FormattingNode node = new FormattingNode(4);
        Node plainNode = new Node(4); // plain Node instance
        assertFalse(node.equals(plainNode));
        assertFalse(node.equals("some string"));
    }

    @Test
    public void equals_handlesNullFormatInfoOnBothSides() {
        FormattingNode a = new FormattingNode(8);
        FormattingNode b = new FormattingNode(8);
        // both have null formatInfo
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_returnsFalse_whenOneFormatInfoIsNull_andOtherIsNot() {
        FormattingNode a = new FormattingNode(9);
        FormattingNode b = new FormattingNode(9);
        b.setFormatInfo(new FormatInfo(1, 1));
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void equals_returnsFalse_whenFormatInfoDiffer() {
        FormattingNode a = new FormattingNode(6);
        FormattingNode b = new FormattingNode(6);
        a.setFormatInfo(new FormatInfo(1, 2));
        b.setFormatInfo(new FormatInfo(2, 3));
        assertFalse(a.equals(b));
    }

    /* --------------------------------------------------------------------- *
     *  hashCode() contract
     * --------------------------------------------------------------------- */

    @Test
    public void hashCode_isConsistentWithEquals_forEqualObjects() {
        FormattingNode x = new FormattingNode(11, "same");
        FormattingNode y = new FormattingNode(11, "same");
        FormatInfo fmt = new FormatInfo(3, 7);
        x.setFormatInfo(fmt);
        y.setFormatInfo(new FormatInfo(3, 7)); // equal to fmt

        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());
    }

    @Test
    public void hashCode_changesWhenFormatInfoChanges() {
        FormattingNode node = new FormattingNode(12);
        int hashBefore = node.hashCode();
        node.setFormatInfo(new FormatInfo(0, 10));
        int hashAfter = node.hashCode();
        assertNotEquals("hashCode should reflect the new formatInfo", hashBefore, hashAfter);
    }

    @Test
    public void hashCode_isStableWhenObjectIsUnchanged() {
        FormattingNode node = new FormattingNode(13, "stable");
        node.setFormatInfo(new FormatInfo(2, 4));
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second);
    }
}
