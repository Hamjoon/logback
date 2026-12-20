package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormattingNodeTest {

    /** Helper to create a FormattingNode with given type and optional value. */
    private FormattingNode createNode(int type, Object value) {
        return (value == null) ? new FormattingNode(type) : new FormattingNode(type, value);
    }

    @Test
    public void testConstructorWithoutValue_setsTypeOnly() {
        int type = 7;
        FormattingNode node = new FormattingNode(type);
        assertEquals("Type should be stored", type, node.getType());
        assertNull("Value should be null when not supplied", node.getValue());
    }

    @Test
    public void testConstructorWithValue_storesTypeAndValue() {
        int type = 3;
        String value = "sample";
        FormattingNode node = new FormattingNode(type, value);
        assertEquals("Type should be stored", type, node.getType());
        assertEquals("Value should be stored", value, node.getValue());
    }

    @Test
    public void testSetAndGetFormatInfo() {
        FormattingNode node = new FormattingNode(1);
        assertNull("Initially formatInfo is null", node.getFormatInfo());

        FormatInfo fmt = new FormatInfo(2, 5, true, false);
        node.setFormatInfo(fmt);
        assertSame("Getter should return the same instance set via setter", fmt, node.getFormatInfo());

        // Change the FormatInfo object after setting to ensure node holds reference
        fmt.setMin(10);
        assertEquals("Updated min should be reflected through node", 10, node.getFormatInfo().getMin());
    }

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        FormattingNode a = new FormattingNode(4, "value");
        FormatInfo fmt = new FormatInfo(1, 3);
        a.setFormatInfo(fmt);

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric with another identical node
        FormattingNode b = new FormattingNode(4, "value");
        b.setFormatInfo(new FormatInfo(1, 3));
        assertTrue("Two identical nodes should be equal", a.equals(b));
        assertTrue("Symmetry: b equals a", b.equals(a));
    }

    @Test
    public void testEqualsWithDifferentTypeOrValue() {
        FormattingNode base = new FormattingNode(5, "val");
        base.setFormatInfo(new FormatInfo(0, 0));

        FormattingNode diffType = new FormattingNode(6, "val");
        diffType.setFormatInfo(new FormatInfo(0, 0));
        assertFalse("Different type should make nodes unequal", base.equals(diffType));

        FormattingNode diffValue = new FormattingNode(5, "different");
        diffValue.setFormatInfo(new FormatInfo(0, 0));
        assertFalse("Different value should make nodes unequal", base.equals(diffValue));
    }

    @Test
    public void testEqualsWithNullOrDifferentClass() {
        FormattingNode node = new FormattingNode(2);
        node.setFormatInfo(new FormatInfo());

        assertFalse("Node should not be equal to null", node.equals(null));
        assertFalse("Node should not be equal to an object of another class", node.equals("some string"));
    }

    @Test
    public void testEqualsWhenFormatInfoIsNull() {
        FormattingNode n1 = new FormattingNode(1, "x");
        FormattingNode n2 = new FormattingNode(1, "x");
        // both formatInfo null
        assertTrue("Both formatInfo null should be equal", n1.equals(n2));

        // one has formatInfo, the other does not
        n1.setFormatInfo(new FormatInfo(2, 4));
        assertFalse("One node with formatInfo and one without should be unequal", n1.equals(n2));
    }

    @Test
    public void testEqualsWhenFormatInfoDiffers() {
        FormattingNode n1 = new FormattingNode(9, "test");
        FormattingNode n2 = new FormattingNode(9, "test");

        n1.setFormatInfo(new FormatInfo(1, 2));
        n2.setFormatInfo(new FormatInfo(3, 4));

        assertFalse("Different FormatInfo instances should make nodes unequal", n1.equals(n2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        FormattingNode nodeA = new FormattingNode(8, "hash");
        nodeA.setFormatInfo(new FormatInfo(5, 10, false, true));

        FormattingNode nodeB = new FormattingNode(8, "hash");
        nodeB.setFormatInfo(new FormatInfo(5, 10, false, true));

        assertTrue("Objects that are equal must have same hashCode", nodeA.equals(nodeB));
        assertEquals("Hash codes must be equal for equal objects", nodeA.hashCode(), nodeB.hashCode());

        // Change formatInfo -> hashCode should change
        nodeB.setFormatInfo(new FormatInfo(0, 0));
        assertFalse("Objects now unequal should likely have different hashCodes", nodeA.hashCode() == nodeB.hashCode());
    }

    @Test
    public void testToStringDoesNotThrowAndContainsType() {
        FormattingNode node = new FormattingNode(12, "toString");
        String str = node.toString();
        assertNotNull("toString should never return null", str);
        assertThat("toString should contain the node type", str, containsString("12"));
    }
}
