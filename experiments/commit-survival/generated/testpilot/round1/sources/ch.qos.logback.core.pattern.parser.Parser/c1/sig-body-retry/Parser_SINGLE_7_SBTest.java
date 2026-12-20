package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_SBTest {

    /**
     * Helper that extracts the keyword from a {@link SimpleKeywordNode}.
     * The actual Logback implementation may expose the keyword via a
     * {@code getKeyword()} method or a private {@code keyword} field.
     */
    private static String extractKeyword(SimpleKeywordNode node) {
        try {
            // try the public accessor first (present in newer Logback versions)
            return (String) SimpleKeywordNode.class.getMethod("getKeyword").invoke(node);
        } catch (Exception ignored) {
            // fall back to direct field access (used in older Logback versions)
            try {
                Field f = SimpleKeywordNode.class.getDeclaredField("keyword");
                f.setAccessible(true);
                return (String) f.get(node);
            } catch (Exception e) {
                throw new AssertionError("Unable to retrieve keyword from SimpleKeywordNode", e);
            }
        }
    }

    @Test
    public void testSINGLE() throws Exception {
        // ----------- case 1: keyword without options -----------
        Parser parserNoOption = new Parser("%msg");
        parserNoOption.setContext(new ContextBase()); // ContextBase implements Context
        Node nodeNoOption = parserNoOption.parse();

        // The root node returned by parse() is a CompositeNode
        assertTrue("Root node should be a CompositeNode", nodeNoOption instanceof CompositeNode);
        CompositeNode rootNoOption = (CompositeNode) nodeNoOption;

        // It should contain exactly one child
        List<Node> childrenNoOption = rootNoOption.getChildren();
        assertEquals("Root should have one child", 1, childrenNoOption.size());

        // The child must be a SimpleKeywordNode with the correct keyword
        Node childNoOption = childrenNoOption.get(0);
        assertTrue("Child should be a SimpleKeywordNode", childNoOption instanceof SimpleKeywordNode);
        SimpleKeywordNode keywordNodeNoOption = (SimpleKeywordNode) childNoOption;
        assertEquals("Keyword value should be 'msg'", "msg", extractKeyword(keywordNodeNoOption));

        // No options should be attached
        List<String> optionsNoOption = keywordNodeNoOption.getOptions();
        assertTrue("Options list should be null or empty when none are supplied",
                optionsNoOption == null || optionsNoOption.isEmpty());

        // ----------- case 2: keyword with options -----------
        Parser parserWithOption = new Parser("%msg{opt1,opt2}");
        parserWithOption.setContext(new ContextBase());
        Node nodeWithOption = parserWithOption.parse();

        assertTrue("Root node should be a CompositeNode", nodeWithOption instanceof CompositeNode);
        CompositeNode rootWithOption = (CompositeNode) nodeWithOption;
        List<Node> childrenWithOption = rootWithOption.getChildren();
        assertEquals("Root should have one child", 1, childrenWithOption.size());

        Node childWithOption = childrenWithOption.get(0);
        assertTrue("Child should be a SimpleKeywordNode", childWithOption instanceof SimpleKeywordNode);
        SimpleKeywordNode keywordNodeWithOption = (SimpleKeywordNode) childWithOption;
        assertEquals("Keyword value should be 'msg'", "msg", extractKeyword(keywordNodeWithOption));

        // Options list should contain the two supplied options in order
        List<String> optionsWithOption = keywordNodeWithOption.getOptions();
        assertEquals("Options list should match supplied values",
                Arrays.asList("opt1", "opt2"),
                optionsWithOption);
    }
}
