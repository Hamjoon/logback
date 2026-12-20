package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class Parser_SINGLE_7_SBTest {

    @Test
    public void testSINGLE() throws Exception {
        // ----------- case 1: keyword without options -----------
        Parser parserNoOption = new Parser("%msg");
        parserNoOption.setContext(new ContextAwareBase());
        Node nodeNoOption = parserNoOption.parse();

        // The root node returned by parse() is a CompositeNode
        assertTrue("Root node should be a CompositeNode", nodeNoOption instanceof CompositeNode);
        CompositeNode rootNoOption = (CompositeNode) nodeNoOption;

        // It should contain exactly one child
        assertEquals("Root should have one child", 1, rootNoOption.getChildCount());

        // The child must be a SimpleKeywordNode with the correct keyword
        FormattingNode childNoOption = rootNoOption.getChildAt(0);
        assertTrue("Child should be a SimpleKeywordNode", childNoOption instanceof SimpleKeywordNode);
        SimpleKeywordNode keywordNodeNoOption = (SimpleKeywordNode) childNoOption;
        assertEquals("Keyword value should be 'msg'", "msg", keywordNodeNoOption.getKeyword());

        // No options should be attached
        assertTrue("Options list should be null or empty when none are supplied",
                keywordNodeNoOption.getOptions() == null || keywordNodeNoOption.getOptions().isEmpty());

        // ----------- case 2: keyword with options -----------
        Parser parserWithOption = new Parser("%msg{opt1,opt2}");
        parserWithOption.setContext(new ContextAwareBase());
        Node nodeWithOption = parserWithOption.parse();

        assertTrue("Root node should be a CompositeNode", nodeWithOption instanceof CompositeNode);
        CompositeNode rootWithOption = (CompositeNode) nodeWithOption;
        assertEquals("Root should have one child", 1, rootWithOption.getChildCount());

        FormattingNode childWithOption = rootWithOption.getChildAt(0);
        assertTrue("Child should be a SimpleKeywordNode", childWithOption instanceof SimpleKeywordNode);
        SimpleKeywordNode keywordNodeWithOption = (SimpleKeywordNode) childWithOption;
        assertEquals("Keyword value should be 'msg'", "msg", keywordNodeWithOption.getKeyword());

        // Options list should contain the two supplied options in order
        assertEquals("Options list should match supplied values",
                Arrays.asList("opt1", "opt2"),
                keywordNodeWithOption.getOptions());
    }
}
