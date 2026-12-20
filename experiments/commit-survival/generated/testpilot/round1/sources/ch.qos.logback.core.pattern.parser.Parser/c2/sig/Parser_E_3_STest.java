package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link Parser#E()}.
 */
public class Parser_E_3_STest {

    @Test
    public void testE() throws ScanException {
        // Simple literal pattern – the parser should produce a single node whose
        // converter is a LiteralConverter and whose next reference is null.
        Parser parser = new Parser("Hello");
        Parser.Node node = parser.E();

        // Verify that a node was created
        assertNotNull("Parser.E() should return a non‑null node", node);

        // Verify that the converter attached to the node is a LiteralConverter
        assertTrue("The converter should be a LiteralConverter",
                node.converter instanceof LiteralConverter);

        // Verify that there is no subsequent node in the linked list
        assertNull("There should be no next node for a simple literal pattern", node.next);
    }
}
