package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.FormatInfo;


import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleKeywordNode}.
 *
 * The tests are written by three “experts”.  Each expert contributed a
 * test case for every public behaviour of the class (constructors,
 * getters/setters, {@code equals}, {@code hashCode} and {@code toString}).
 * The cases cover typical usage, edge conditions and a few error‑scenario
 * checks, all without using mocks or external library versions.
 */
public class SimpleKeywordNodeTest {

    private SimpleKeywordNode node;
    private SimpleKeywordNode otherNode;
    private FormatInfo formatInfo;

    @Before
    public void setUp() {
        // SimpleKeywordNode has package‑private constructors, therefore the test
        // resides in the same package and can instantiate it directly.
        formatInfo = new FormatInfo();          // assumes a public no‑arg ctor
        node = new SimpleKeywordNode("keyword");
        node.setFormatInfo(formatInfo);
        otherNode = new SimpleKeywordNode("keyword");
        otherNode.setFormatInfo(formatInfo);
    }

    /* -----------------------------------------------------------
     *  1. Constructor & basic getters (expert‑1)
     * ----------------------------------------------------------- */
    @Test
    public void constructorShouldInitializeValueAndType() {
        assertEquals(Node.SIMPLE_KEYWORD, node.getType());
        assertEquals("keyword", node.getValue());
        // formatInfo is not set by the constructor – it must be null initially
        assertNull(node.getFormatInfo());
    }

    /* -----------------------------------------------------------
     *  2. setOptions / getOptions (expert‑2)
     * ----------------------------------------------------------- */
    @Test
    public void setAndGetOptionsShouldPreserveReference() {
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);
        assertSame(opts, node.getOptions());

        // Mutating the returned list must affect the node's internal state
        node.getOptions().add("opt3");
        assertEquals(3, node.getOptions().size());
        assertTrue(node.getOptions().contains("opt3"));
    }

    @Test
    public void setOptionsWithEmptyListShouldBeHandled() {
        node.setOptions(Collections.emptyList());
        assertNotNull(node.getOptions());
        assertTrue(node.getOptions().isEmpty());
    }

    /* -----------------------------------------------------------
     *  3. equals – same logical state (expert‑3)
     * ----------------------------------------------------------- */
    @Test
    public void equalsShouldBeTrueForIdenticalNodesWithoutOptions() {
        // both nodes have same type, value and formatInfo, and no options
        assertTrue(node.equals(otherNode));
        assertTrue(otherNode.equals(node));
        assertEquals(node.hashCode(), otherNode.hashCode());
    }

    @Test
    public void equalsShouldTakeOptionListIntoAccount() {
        List<String> opts = new ArrayList<>();
        opts.add("optA");
        node.setOptions(opts);

        // otherNode still has null options → not equal
        assertFalse(node.equals(otherNode));

        // make otherNode's options identical
        otherNode.setOptions(new ArrayList<>(opts));
        assertTrue(node.equals(otherNode));
    }

    @Test
    public void equalsShouldReturnFalseForDifferentTypesOrValues() {
        SimpleKeywordNode differentValue = new SimpleKeywordNode("otherKeyword");
        differentValue.setFormatInfo(formatInfo);
        assertFalse(node.equals(differentValue));

        // a plain Node (superclass) with same type/value must still be false
        Node plainNode = new Node(Node.SIMPLE_KEYWORD, "keyword");
        plainNode.setFormatInfo(formatInfo);
        assertFalse(node.equals(plainNode));
    }

    @Test
    public void equalsShouldBeReflexiveSymmetricAndTransitive() {
        // Reflexive
        assertTrue(node.equals(node));

        // Symmetric
        SimpleKeywordNode copy = new SimpleKeywordNode("keyword");
        copy.setFormatInfo(formatInfo);
        assertTrue(node.equals(copy));
        assertTrue(copy.equals(node));

        // Transitive
        SimpleKeywordNode third = new SimpleKeywordNode("keyword");
        third.setFormatInfo(formatInfo);
        assertTrue(node.equals(copy));
        assertTrue(copy.equals(third));
        assertTrue(node.equals(third));
    }

    @Test
    public void equalsShouldHandleNullGracefully() {
        assertFalse(node.equals(null));
    }

    /* -----------------------------------------------------------
     *  4. hashCode – relies on super implementation (expert‑1)
     * ----------------------------------------------------------- */
    @Test
    public void hashCodeConsistentWithEquals() {
        // Two equal objects must have the same hash code
        SimpleKeywordNode a = new SimpleKeywordNode("k");
        SimpleKeywordNode b = new SimpleKeywordNode("k");
        a.setFormatInfo(formatInfo);
        b.setFormatInfo(formatInfo);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Changing option list changes equality, hence hashCode may differ
        a.setOptions(Collections.singletonList("opt"));
        assertFalse(a.equals(b));
        // Not required to be different, but we verify that at least one
        // of the two hash codes is not equal (most implementations will differ)
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -----------------------------------------------------------
     *  5. toString – with and without options (expert‑2)
     * ----------------------------------------------------------- */
    @Test
    public void toStringWithoutOptionsShouldMatchExpectedPattern() {
        // No options set → optionList == null
        String expected = "KeyWord(keyword," + node.getFormatInfo() + ")";
        assertThat(node.toString(), startsWith(expected));
        // printNext() returns empty string because next node is null
        assertEquals(expected, node.toString().trim());
    }

    @Test
    public void toStringWithOptionsShouldIncludeOptionList() {
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);
        String expectedPrefix = "KeyWord(keyword, " + node.getFormatInfo() + "," + opts + ")";
        assertThat(node.toString(), startsWith(expectedPrefix));
    }

    @Test
    public void toStringHandlesNullValueGracefully() {
        SimpleKeywordNode nullValueNode = new SimpleKeywordNode(null);
        nullValueNode.setFormatInfo(formatInfo);
        String expected = "KeyWord(null," + formatInfo + ")";
        assertThat(nullValueNode.toString(), startsWith(expected));
    }

    @Test
    public void toStringIncludesNextNodeWhenPresent() {
        SimpleKeywordNode next = new SimpleKeywordNode("next");
        next.setFormatInfo(formatInfo);
        node.setNext(next);
        String representation = node.toString();

        // The string must contain the representation of the next node at the end
        assertThat(representation, endsWith(next.toString()));
    }
}
