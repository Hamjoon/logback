package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_SBTest {

    @Test
    public void testCOMPOSITE() throws Exception {
        // -------------------------------------------------
        // 1) Valid composite pattern with options
        // -------------------------------------------------
        // The Parser constructor that accepts the pattern string is the one
        // required by the current Logback API.
        Parser parser = new Parser("%replace(%msg){'foo','bar'}");
        parser.setContext(new ContextBase());

        // parse() now takes no arguments; the pattern was supplied to the
        // constructor above.
        List<Parser.Node> nodes = parser.parse();

        // there should be exactly one top‑level node
        assertEquals("Expected a single top‑level node", 1, nodes.size());

        Parser.Node topNode = nodes.get(0);
        assertTrue("Top node should be a CompositeNode", topNode instanceof Parser.CompositeNode);
        Parser.CompositeNode compositeNode = (Parser.CompositeNode) topNode;

        // keyword must be the one we passed to COMPOSITE
        assertEquals("replace", compositeNode.getKeyword());

        // child node must be the parsed %msg node
        Parser.Node child = compositeNode.getChildNode();
        assertTrue("Child node should be a SimpleKeywordNode", child instanceof Parser.SimpleKeywordNode);
        Parser.SimpleKeywordNode msgNode = (Parser.SimpleKeywordNode) child;
        assertEquals("msg", msgNode.getKeyword());

        // options list must contain the two strings we supplied
        List<String> options = compositeNode.getOptions();
        assertNotNull("Options list should not be null", options);
        assertThat("Options list should contain the expected values",
                options, Matchers.contains("foo", "bar"));

        // -------------------------------------------------
        // 2) Invalid composite pattern – missing right parenthesis
        // -------------------------------------------------
        Parser badParser = new Parser("%replace(%msg{'foo','bar'}");
        badParser.setContext(new ContextBase());

        try {
            // parse() will throw ScanException because the pattern is malformed
            badParser.parse();
            fail("Expected ScanException due to missing RIGHT_PARENTHESIS");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected token
            assertThat(e.getMessage(), Matchers.containsString("RIGHT_PARENTHESIS"));
        }
    }
}
