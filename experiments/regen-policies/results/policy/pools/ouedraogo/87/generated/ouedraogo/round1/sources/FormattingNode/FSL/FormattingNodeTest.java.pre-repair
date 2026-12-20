package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* --------------------------------------------------------------
     *  Constructor & basic getters / setters
     * -------------------------------------------------------------- */
    @Test
    public void constructorWithTypeOnly_ShouldInitializeFields() {
        int type = 42;
        FormattingNode node = new FormattingNode(type);
        assertEquals("type must be stored", type, node.getType());
        assertNull("value should be null when not supplied", node.getValue());
        assertNull("formatInfo is initially null", node.getFormatInfo());
    }

    @Test
    public void constructorWithTypeAndValue_ShouldInitializeAllFields() {
        int type = 7;
        String value = "payload";
        FormattingNode node = new FormattingNode(type, value);
        assertEquals(type, node.getType());
        assertEquals(value, node.getValue());
        assertNull(node.getFormatInfo());
    }

    @Test
    public void setAndGetFormatInfo_ShouldReturnSameInstance() {
        FormattingNode node = new FormattingNode(1);
        FormatInfo fi = new FormatInfo(2, 5, true, false);
        node.setFormatInfo(fi);
        assertSame("getter must return the exact instance set via setter", fi, node.getFormatInfo());
    }

    /* --------------------------------------------------------------
     *  Equality – same instance
     * -------------------------------------------------------------- */
    @Test
    public void equals_SameInstance_ShouldBeTrue() {
        FormattingNode node = new FormattingNode(3, "v");
        node.setFormatInfo(new FormatInfo(1, 2));
        assertTrue(node.equals(node));
    }

    /* --------------------------------------------------------------
     *  Equality – null / different class
     * -------------------------------------------------------------- */
    @Test
    public void equals_NullOrDifferentClass_ShouldBeFalse() {
        FormattingNode node = new FormattingNode(1);
        assertFalse(node.equals(null));

        Node plainNode = new Node(1);
        assertFalse(node.equals(plainNode));
    }

    /* --------------------------------------------------------------
     *  Equality – different super fields (type / value)
     * -------------------------------------------------------------- */
    @Test
    public void equals_DifferentSuperFields_ShouldBeFalse() {
        FormattingNode a = new FormattingNode(10, "A");
        FormattingNode b = new FormattingNode(20, "A"); // different type
        assertFalse(a.equals(b));

        FormattingNode c = new FormattingNode(10, "C"); // same type, different value
        assertFalse(a.equals(c));
    }

    /* --------------------------------------------------------------
     *  Equality – same super fields, different formatInfo
     * -------------------------------------------------------------- */
    @Test
    public void equals_SameSuperButDifferentFormatInfo_ShouldBeFalse() {
        FormattingNode a = new FormattingNode(5, "x");
        FormattingNode b = new FormattingNode(5, "x");

        a.setFormatInfo(new FormatInfo(1, 3));
        b.setFormatInfo(new FormatInfo(2, 4)); // different min/max

        assertFalse(a.equals(b));
    }

    /* --------------------------------------------------------------
     *  Equality – same super fields, one null formatInfo
     * -------------------------------------------------------------- */
    @Test
    public void equals_OneNullFormatInfo_ShouldBeFalse() {
        FormattingNode a = new FormattingNode(8, "y");
        FormattingNode b = new FormattingNode(8, "y");

        a.setFormatInfo(new FormatInfo(0, 0));
        // b.formatInfo stays null

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    /* --------------------------------------------------------------
     *  Equality – both formatInfo null
     * -------------------------------------------------------------- */
    @Test
    public void equals_BothFormatInfoNull_ShouldBeTrue() {
        FormattingNode a = new FormattingNode(9, "z");
        FormattingNode b = new FormattingNode(9, "z");
        // both have null formatInfo
        assertTrue(a.equals(b));
    }

    /* --------------------------------------------------------------
     *  Equality – both formatInfo equal
     * -------------------------------------------------------------- */
    @Test
    public void equals_BothFormatInfoEqual_ShouldBeTrue() {
        FormattingNode a = new FormattingNode(11, "same");
        FormattingNode b = new FormattingNode(11, "same");

        FormatInfo fi = new FormatInfo(3, 6, false, true);
        a.setFormatInfo(fi);
        b.setFormatInfo(new FormatInfo(3, 6, false, true)); // distinct but equal instance

        assertTrue(a.equals(b));
    }

    /* --------------------------------------------------------------
     *  hashCode – contract with equals
     * -------------------------------------------------------------- */
    @Test
    public void hashCode_EqualObjects_ShouldHaveSameHashCode() {
        FormattingNode a = new FormattingNode(12, "hash");
        FormattingNode b = new FormattingNode(12, "hash");

        FormatInfo fi = new FormatInfo(2, 4);
        a.setFormatInfo(fi);
        b.setFormatInfo(new FormatInfo(2, 4));

        assertTrue(a.equals(b));
        assertEquals("hashCode must be identical for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_DifferentObjects_ShouldUsuallyDiffer() {
        FormattingNode a = new FormattingNode(13, "a");
        FormattingNode b = new FormattingNode(13, "b"); // same type, different value

        a.setFormatInfo(new FormatInfo(1, 1));
        b.setFormatInfo(new FormatInfo(1, 1));

        // They are not equal; hash codes are allowed to collide but unlikely here.
        assertFalse(a.equals(b));
        assertNotEquals("different nodes should produce different hash codes (most of the time)", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------
     *  toString – inherited from Node (basic sanity check)
     * -------------------------------------------------------------- */
    @Test
    public void toString_ShouldContainTypeAndValue() {
        FormattingNode node = new FormattingNode(99, "val");
        String s = node.toString();
        assertNotNull(s);
        assertThat(s, org.hamcrest.Matchers.containsString("99"));
        assertThat(s, org.hamcrest.Matchers.containsString("val"));
    }
}
