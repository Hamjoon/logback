package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link SimpleKeywordNode#toString()}.
 *
 * The original test relied on a constructor and a {@code FormatInfo} class that are
 * not present in the version of Logback used for the kata.  This fixed version
 * creates a {@code SimpleKeywordNode} using the available constructor
 * {@code SimpleKeywordNode(Object)} and sets the internal fields {@code optionList}
 * and {@code formatInfo} via reflection.  A mock {@code Node} is injected as the
 * {@code next} field so that the string representation of the linked node can be
 * verified.
 */
public class SimpleKeywordNode_toString_5_SBTest {

    /**
     * Helper to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testToString() throws Exception {
        /* -------------------------------------------------
         *  1️⃣  optionList == null  &&  formatInfo == null
         * ------------------------------------------------- */
        // SimpleKeywordNode has a constructor that accepts a single Object (the keyword)
        SimpleKeywordNode node1 = new SimpleKeywordNode("key1");

        // mock a next node whose toString() returns a known marker
        Node mockNext1 = Mockito.mock(Node.class);
        Mockito.when(mockNext1.toString()).thenReturn("NEXT1");

        // inject the mock as the 'next' field (declared in the superclass Node)
        setField(node1, "next", mockNext1);

        // optionList and formatInfo are left as null (default)
        String result1 = node1.toString();

        // Expected prefix when optionList is null
        assertThat(result1, Matchers.startsWith("KeyWord(key1,null)"));
        // The mocked next node must be appended
        assertThat(result1, Matchers.endsWith("NEXT1"));

        /* -------------------------------------------------
         *  2️⃣  optionList != null  &&  formatInfo != null
         * ------------------------------------------------- */
        List<String> opts = Collections.singletonList("opt");

        // create a mock formatInfo that returns a predictable string
        Object mockFormatInfo = Mockito.mock(Object.class);
        Mockito.when(mockFormatInfo.toString()).thenReturn("FI");

        SimpleKeywordNode node2 = new SimpleKeywordNode("key2");

        // set the internal optionList and formatInfo fields
        setField(node2, "optionList", opts);
        setField(node2, "formatInfo", mockFormatInfo);

        // mock the next node
        Node mockNext2 = Mockito.mock(Node.class);
        Mockito.when(mockNext2.toString()).thenReturn("NEXT2");
        setField(node2, "next", mockNext2);

        String result2 = node2.toString();

        // The string must contain the keyword, the option list and the formatInfo string
        assertThat(result2, Matchers.containsString("KeyWord(key2,"));
        assertThat(result2, Matchers.containsString(opts.toString()));
        assertThat(result2, Matchers.containsString("FI"));
        // The mocked next node must be appended
        assertThat(result2, Matchers.endsWith("NEXT2"));
    }
}
