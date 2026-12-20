package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.FormatInfo;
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
 */
public class SimpleKeywordNode_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        /* -------------------------------------------------
         *  1️⃣  optionList == null  &&  formatInfo == null
         * ------------------------------------------------- */
        SimpleKeywordNode node1 = new SimpleKeywordNode("key1", null, null);

        // mock a next node whose toString() returns a known marker
        Node mockNext1 = Mockito.mock(Node.class);
        Mockito.when(mockNext1.toString()).thenReturn("NEXT1");

        // inject the mock as the 'next' field (declared in the superclass Node)
        Field nextField = SimpleKeywordNode.class.getSuperclass().getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node1, mockNext1);

        String result1 = node1.toString();

        // Expected prefix when optionList is null
        assertThat(result1, Matchers.startsWith("KeyWord(key1,null)"));
        // The mocked next node must be appended
        assertThat(result1, Matchers.endsWith("NEXT1"));

        /* -------------------------------------------------
         *  2️⃣  optionList != null  &&  formatInfo != null
         * ------------------------------------------------- */
        List<String> opts = Collections.singletonList("opt");
        FormatInfo fi = new FormatInfo();               // default FormatInfo instance
        SimpleKeywordNode node2 = new SimpleKeywordNode("key2", opts, fi);

        Node mockNext2 = Mockito.mock(Node.class);
        Mockito.when(mockNext2.toString()).thenReturn("NEXT2");
        nextField.set(node2, mockNext2);

        String result2 = node2.toString();

        // The string must contain the value, the formatInfo and the option list
        assertThat(result2, Matchers.containsString("KeyWord(key2, "));
        assertThat(result2, Matchers.containsString(fi.toString()));
        assertThat(result2, Matchers.containsString(opts.toString()));
        // The mocked next node must be appended
        assertThat(result2, Matchers.endsWith("NEXT2"));
    }
}
