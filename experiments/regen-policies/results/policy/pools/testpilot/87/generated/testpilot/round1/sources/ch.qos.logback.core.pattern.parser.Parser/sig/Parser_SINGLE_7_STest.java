package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_SINGLE_7_STest {

    @Test
    public void testSINGLE() throws ScanException {
        // 1. Literal pattern – SINGLE() should return a LiteralNode containing the exact text.
        Parser literalParser = new Parser("Hello World");
        Parser.FormattingNode literalNode = literalParser.SINGLE();
        assertTrue("Expected a LiteralNode for a plain text pattern",
                literalNode instanceof Parser.LiteralNode);
        Parser.LiteralNode ln = (Parser.LiteralNode) literalNode;
        assertEquals("Hello World", ln.getLiteral());

        // 2. Conversion pattern – SINGLE() should return a ConverterNode.
        Parser converterParser = new Parser("%msg");
        Parser.FormattingNode converterNode = converterParser.SINGLE();
        assertTrue("Expected a ConverterNode for a conversion specifier",
                converterNode instanceof Parser.ConverterNode);
        // The ConverterNode holds a Converter; we only verify that the converter is non‑null.
        Parser.ConverterNode cn = (Parser.ConverterNode) converterNode;
        assertNotNull("Converter should have been instantiated", cn.getConverter());
    }
}
