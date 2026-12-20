package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    @Test
    public void testT() throws ScanException {
        // ----- case 1 : a plain literal -----
        Parser literalParser = new Parser("Hello");
        Parser.Node literalNode = literalParser.T();

        // the node must be a LITERAL node and contain the original text
        assertEquals(Parser.Node.LITERAL, literalNode.getType());
        assertEquals("Hello", literalNode.getValue());

        // ----- case 2 : a percent token with a format modifier -----
        // pattern "%-5level" -> format modifier "-5" followed by the "level" keyword
        Parser fmtParser = new Parser("%-5level");
        Parser.Node fmtNode = fmtParser.T();

        // the returned node must be a FormattingNode (a subclass of Node)
        assertTrue(fmtNode instanceof Parser.FormattingNode);
        Parser.FormattingNode formattingNode = (Parser.FormattingNode) fmtNode;

        // the FormattingNode must have a non‑null FormatInfo with the expected minimum length
        FormatInfo fi = formattingNode.getFormatInfo();
        assertNotNull(fi);
        // "-5" means a minimum length of -5 (left‑justified padding)
        assertEquals(-5, fi.getMinLength());
    }
}
