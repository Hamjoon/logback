package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_SBTest {

    @Test
    public void testCOMPOSITE() throws Exception {
        // -------------------------------------------------
        // 1) Valid composite pattern with options
        // -------------------------------------------------
        Parser parser = new Parser();
        parser.setContext(new ContextBase());

        // pattern: %replace(%msg){'foo','bar'}
        List<Parser.Node> nodes = parser.parse("%replace(%msg){'foo','bar'}");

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
        try {
            // pattern missing the closing ')': %replace(%msg{'foo','bar'}
            parser.parse("%replace(%msg{'foo','bar'}");
            fail("Expected ScanException due to missing RIGHT_PARENTHESIS");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected token
            assertThat(e.getMessage(), Matchers.containsString("Expecting RIGHT_PARENTHESIS"));
        }
    }
}
