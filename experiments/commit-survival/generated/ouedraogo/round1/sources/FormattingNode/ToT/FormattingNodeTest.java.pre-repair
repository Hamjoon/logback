package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingNodeTest {

    /* --------------------------------------------------------------------- */
    /* Constructors                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_typeOnly_initializesFields() {
        int type = 42;
        FormattingNode node = new FormattingNode(type);
        assertEquals("type should be stored", type, node.getType());
        assertNull("value should be null when not supplied", node.getValue());
        assertNull("formatInfo should be null by default", node.getFormatInfo());
        assertNull("next should be null by default", node.getNext());
    }

    @Test
    public void constructor_typeAndValue_initializesAllFields() {
        int type = 7;
        String value = "sample";
        FormattingNode node = new FormattingNode(type, value);
        assertEquals("type should be stored", type, node.getType());
        assertEquals("value should be stored", value, node.getValue());
        assertNull("formatInfo should be null by default", node.getFormatInfo());
    }

    /* --------------------------------------------------------------------- */
    /* Getter / Setter for FormatInfo                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetFormatInfo_roundTrip() {
        FormattingNode node = new FormattingNode(1);
        FormatInfo fmt = new FormatInfo(2, 10, true, false);
        node.setFormatInfo(fmt);
        assertSame("getter should return the same instance set by setter", fmt, node.getFormatInfo());
    }

    @Test
    public void setFormatInfo_toNull_resetsValue() {
        FormattingNode node = new FormattingNode(1);
        node.setFormatInfo(new FormatInfo(1, 5));
        node.setFormatInfo(null);
        assertNull("formatInfo should be null after setting null", node.getFormatInfo());
    }

    /* --------------------------------------------------------------------- */
    /* equals()                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void equals_reflexive() {
        FormattingNode node = new FormattingNode(3, "val");
        assertTrue("object must be equal to itself", node.equals(node));
    }

    @Test
    public void equals_nullIsFalse() {
        FormattingNode node = new FormattingNode(3);
        assertFalse("comparison with null must return false", node.equals(null));
    }

    @Test
    public void equals_differentClassIsFalse() {
        FormattingNode node = new FormattingNode(3);
        Node other = new Node(3); // plain Node, not a FormattingNode
        assertFalse("different runtime class should not be equal", node.equals(other));
    }

    @Test
    public void equals_differentSuperFieldsIsFalse() {
        FormattingNode a = new FormattingNode(1, "a");
        FormattingNode b = new FormattingNode(2, "a"); // different type
        assertFalse("different type (super field) must make nodes unequal", a.equals(b));
    }

    @Test
    public void equals_sameSuperFieldsDifferentFormatInfo_false() {
        FormattingNode a = new FormattingNode(5, "x");
        FormattingNode b = new FormattingNode(5, "x");
        a.setFormatInfo(new FormatInfo(1, 2));
        b.setFormatInfo(new FormatInfo(3, 4));
        assertFalse("different formatInfo objects should make nodes unequal", a.equals(b));
    }

    @Test
    public void equals_bothFormatInfoNull_true() {
        FormattingNode a = new FormattingNode(9);
        FormattingNode b = new FormattingNode(9);
        assertTrue("both formatInfo null should be equal when super fields match", a.equals(b));
    }

    @Test
    public void equals_oneFormatInfoNull_false() {
        FormattingNode a = new FormattingNode(9);
        FormattingNode b = new FormattingNode(9);
        b.setFormatInfo(new FormatInfo(1, 3));
        assertFalse("one null formatInfo and one non‑null should be unequal", a.equals(b));
    }

    @Test
    public void equals_sameFormatInfo_true() {
        FormattingNode a = new FormattingNode(8);
        FormattingNode b = new FormattingNode(8);
        FormatInfo fmt = new FormatInfo(2, 6, false, true);
        a.setFormatInfo(fmt);
        b.setFormatInfo(new FormatInfo(2, 6, false, true)); // equal but distinct instance
        assertTrue("nodes with equal formatInfo should be equal", a.equals(b));
    }

    @Test
    public void equals_isSymmetric() {
        FormattingNode a = new FormattingNode(4, "sym");
        FormattingNode b = new FormattingNode(4, "sym");
        a.setFormatInfo(new FormatInfo(0, 0));
        b.setFormatInfo(new FormatInfo(0, 0));
        assertTrue(a.equals(b) && b.equals(a));
    }

    @Test
    public void equals_isTransitive() {
        FormattingNode a = new FormattingNode(6);
        FormattingNode b = new FormattingNode(6);
        FormattingNode c = new FormattingNode(6);
        FormatInfo fmt = new FormatInfo(1, 1);
        a.setFormatInfo(fmt);
        b.setFormatInfo(new FormatInfo(1, 1));
        c.setFormatInfo(new FormatInfo(1, 1));
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    /* --------------------------------------------------------------------- */
    /* hashCode()                                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void hashCode_consistency_withEquals_sameSuperAndFormatInfo() {
        FormattingNode a = new FormattingNode(11, "hash");
        FormattingNode b = new FormattingNode(11, "hash");
        FormatInfo fmt = new FormatInfo(5, 15);
        a.setFormatInfo(fmt);
        b.setFormatInfo(new FormatInfo(5, 15));
        assertTrue("equal objects must have equal hashCodes", a.equals(b));
        assertEquals("hashCodes must be equal for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_changesWhenFormatInfoChanges() {
        FormattingNode node = new FormattingNode(13);
        int hashBefore = node.hashCode();
        node.setFormatInfo(new FormatInfo(1, 2));
        int hashAfter = node.hashCode();
        assertNotEquals("hashCode should reflect change in formatInfo", hashBefore, hashAfter);
    }

    @Test
    public void hashCode_whenFormatInfoNull_matchesSuperHashCode() {
        FormattingNode node = new FormattingNode(99);
        int expected = node.getClass().getSuperclass().cast(node).hashCode(); // super.hashCode()
        // Directly compute expected via super implementation (Node.hashCode()) via a fresh Node
        Node superNode = new Node(99);
        int superHash = superNode.hashCode();
        assertEquals("hashCode without formatInfo must be super's hashCode plus 0", superHash, node.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /* toString() (inherited) – sanity check that it does not throw          */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_doesNotThrow_andReturnsNonNull() {
        FormattingNode node = new FormattingNode(1, "val");
        node.setFormatInfo(new FormatInfo(2, 4));
        String s = node.toString();
        assertNotNull("toString should never return null", s);
        assertThat(s, containsString("FormattingNode"));
    }
}
