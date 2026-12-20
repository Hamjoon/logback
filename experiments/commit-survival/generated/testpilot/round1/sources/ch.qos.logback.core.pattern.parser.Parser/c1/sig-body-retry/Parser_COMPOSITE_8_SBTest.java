package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/* Import the concrete node classes – they are top‑level classes in the same
 * package, not inner classes of {@link Parser}. */
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.ConversionNode;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_SBTest {

    @Test
    public void testCOMPOSITE() throws ScanException {
        // -----------------------------------------------------------------
        // Successful parsing of a composite conversion with options
        // -----------------------------------------------------------------
        Parser parser = new Parser("%replace(%msg){'foo','bar'}");
        Node rootNode = parser.parse(); // triggers COMPOSITE internally

        // The root node must be a CompositeNode with keyword "replace"
        assertTrue("Root node should be a CompositeNode", rootNode instanceof CompositeNode);
        CompositeNode compositeNode = (CompositeNode) rootNode;
        assertEquals("Composite keyword", "replace", compositeNode.getKeyword());

        // The child of the composite must be a ConversionNode for "%msg"
        Node childNode = compositeNode.getChildNode();
        assertTrue("Child node should be a ConversionNode", childNode instanceof ConversionNode);
        ConversionNode conversionNode = (ConversionNode) childNode;
        assertEquals("Conversion word of child node", "msg", conversionNode.getConversionWord());

        // Options supplied after the composite must be parsed correctly
        List<String> options = compositeNode.getOptions();
        assertNotNull("Options list should not be null", options);
        assertEquals("Number of options", 2, options.size());
        assertEquals("First option", "foo", options.get(0));
        assertEquals("Second option", "bar", options.get(1));

        // -----------------------------------------------------------------
        // Failure case: missing right parenthesis should raise ScanException
        // -----------------------------------------------------------------
        Parser faultyParser = new Parser("%replace(%msg");
        try {
            faultyParser.parse();
            fail("Expected ScanException due to missing RIGHT_PARENTHESIS token");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected token
            assertThat(e.getMessage(), Matchers.containsString("Expecting RIGHT_PARENTHESIS"));
        }
    }
}
