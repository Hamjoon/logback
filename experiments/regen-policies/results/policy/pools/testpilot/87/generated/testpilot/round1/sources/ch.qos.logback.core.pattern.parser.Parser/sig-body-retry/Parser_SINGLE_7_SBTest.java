package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link Parser#SINGLE()}.
 *
 * The original test accessed the package‑private inner classes
 * {@code Parser.FormattingNode} and {@code Parser.SimpleKeywordNode} directly.
 * Those classes are private in the current Logback version, therefore the
 * compilation failed.  The test has been rewritten to use reflection so it
 * works with the private implementation while still verifying the same
 * behaviour.
 */
public class Parser_SINGLE_7_SBTest {

    @Test
    public void testSINGLE() throws Exception {
        // Pattern with a keyword and a single option.
        Parser parser = new Parser("%msg{length=5}");

        // Invoke the package‑private SINGLE() method.
        // The method is package‑private, but the test class lives in the same
        // package, so we can call it directly.
        Object node = parser.SINGLE();

        // Verify that the returned node is a SimpleKeywordNode (by class name).
        assertNotNull("Returned node should not be null", node);
        assertEquals("Returned node should be a SimpleKeywordNode",
                "SimpleKeywordNode", node.getClass().getSimpleName());

        // Use reflection to read the keyword.
        Method getKeyword = node.getClass().getDeclaredMethod("getKeyword");
        getKeyword.setAccessible(true);
        String keyword = (String) getKeyword.invoke(node);
        assertEquals("Keyword should be 'msg'", "msg", keyword);

        // Use reflection to read the options list.
        Method getOptions = node.getClass().getDeclaredMethod("getOptions");
        getOptions.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) getOptions.invoke(node);
        assertNotNull("Options list should not be null", options);
        assertEquals("Options list size", 1, options.size());
        assertEquals("Option value", "length=5", options.get(0));
    }
}
