package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SimpleKeywordNodeTest {

    /* --------------------------------------------------------------------- */
    /*  getOptions / setOptions                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetSetOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");

        // initially null
        assertNull(node.getOptions());

        // set a non‑null list
        List<String> opts = new ArrayList<>(Arrays.asList("opt1", "opt2"));
        node.setOptions(opts);
        assertSame(opts, node.getOptions());

        // set back to null
        node.setOptions(null);
        assertNull(node.getOptions());
    }

    /* --------------------------------------------------------------------- */
    /*  equals – reflexive, symmetric, null handling, different classes      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        SimpleKeywordNode node = new SimpleKeywordNode("foo");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsWithSameValueAndNullOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("bar");
        SimpleKeywordNode n2 = new SimpleKeywordNode("bar");
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));
    }

    @Test
    public void testEqualsWithDifferentValue() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("alpha");
        SimpleKeywordNode n2 = new SimpleKeywordNode("beta");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsWithSameValueDifferentOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("gamma");
        SimpleKeywordNode n2 = new SimpleKeywordNode("gamma");

        n1.setOptions(Collections.singletonList("opt"));
        n2.setOptions(Collections.singletonList("other"));

        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsBothWithNullOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("delta");
        SimpleKeywordNode n2 = new SimpleKeywordNode("delta");
        n1.setOptions(null);
        n2.setOptions(null);
        assertTrue(n1.equals(n2));
    }

    @Test
    public void testEqualsOptionListNullVsNonNull() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("epsilon");
        SimpleKeywordNode n2 = new SimpleKeywordNode("epsilon");

        n1.setOptions(null);
        n2.setOptions(Collections.singletonList("opt"));

        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsAgainstDifferentClass() {
        SimpleKeywordNode node = new SimpleKeywordNode("zeta");
        Node other = new Node(Node.SIMPLE_KEYWORD, "zeta"); // use the base class directly
        assertFalse(node.equals(other));
    }

    /* --------------------------------------------------------------------- */
    /*  hashCode – must be consistent with equals                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistency() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("theta");
        SimpleKeywordNode n2 = new SimpleKeywordNode("theta");

        // no options – both objects are equal, hashCodes must match
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());

        // now add identical options
        List<String> opts = Arrays.asList("optA", "optB");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts)); // a different list instance but equal content
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  toString – without options, with options, with next node              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringWithoutOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("plain");
        // we do not touch formatInfo – it stays null (the default)
        String s = node.toString();

        // Expected pattern: KeyWord(value,formatInfo) without a third comma
        assertTrue("String should start with KeyWord(", s.startsWith("KeyWord("));
        assertTrue(s.contains("plain"));
        assertTrue(s.contains("null)")); // formatInfo is null
        // there must be exactly two commas inside the parentheses
        int commaCount = s.substring(0, s.indexOf(')')).split(",").length - 1;
        assertEquals(2, commaCount);
    }

    @Test
    public void testToStringWithOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("withOpts");
        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);

        // give the node a non‑null FormatInfo so the string is deterministic
        node.setFormatInfo(new FormatInfo());

        String s = node.toString();

        // The string should contain the option list representation
        assertTrue(s.startsWith("KeyWord("));
        assertTrue(s.contains("withOpts"));
        assertTrue(s.contains(opts.toString()));
        // there must be three commas inside the parentheses (value, formatInfo, options)
        int commaCount = s.substring(0, s.indexOf(')')).split(",").length - 1;
        assertEquals(3, commaCount);
    }

    @Test
    public void testToStringWithNextNode() {
        SimpleKeywordNode first = new SimpleKeywordNode("first");
        SimpleKeywordNode second = new SimpleKeywordNode("second");

        // set the second node as the next of the first
        first.setNext(second);

        String result = first.toString();

        // The result must end with the string representation of the second node
        assertTrue(result.endsWith(second.toString()));
        // Also verify that the first part still contains the expected keyword description
        assertTrue(result.startsWith("KeyWord(first"));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks for the protected constructor               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testProtectedConstructorViaSubclass() {
        // Create an anonymous subclass to expose the protected ctor
        SimpleKeywordNode node = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "subclassed") { };
        assertEquals("subclassed", node.getValue());
        assertEquals(Node.SIMPLE_KEYWORD, node.getType());
    }
}
