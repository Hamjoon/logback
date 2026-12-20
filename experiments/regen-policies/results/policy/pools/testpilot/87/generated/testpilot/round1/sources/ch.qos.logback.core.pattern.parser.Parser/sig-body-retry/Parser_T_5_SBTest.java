package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    @Test
    public void testT() throws ScanException {
        // ----- case 1 : a plain literal -----
        Parser literalParser = new Parser("Hello");
        List<Parser.Node> literalNodes = literalParser.parse();
        assertFalse("Parser should return at least one node", literalNodes.isEmpty());

        Parser.Node literalNode = literalNodes.get(0);
        // the node must be a LITERAL node and contain the original text
        assertEquals("Node type must be LITERAL", Parser.LITERAL, literalNode.getType());
        assertEquals("Node value must match the input literal", "Hello", literalNode.getValue());

        // ----- case 2 : a percent token with a format modifier -----
        // pattern "%-5level" -> format modifier "-5" followed by the "level" keyword
        Parser fmtParser = new Parser("%-5level");
        List<Parser.Node> fmtNodes = fmtParser.parse();
        assertFalse("Parser should return at least one node for the format token", fmtNodes.isEmpty());

        Parser.Node fmtNode = fmtNodes.get(0);
        // the returned node must be a FormattingNode (a subclass of Node)
        assertTrue("Node must be an instance of FormattingNode", fmtNode instanceof Parser.FormattingNode);
        Parser.FormattingNode formattingNode = (Parser.FormattingNode) fmtNode;

        // the FormattingNode must have a non‑null FormatInfo with the expected minimum length
        FormatInfo fi = formattingNode.getFormatInfo();
        assertNotNull("FormattingNode must contain a FormatInfo object", fi);
        // "-5" means left‑justified padding with a minimum width of 5.
        // In Logback's FormatInfo the minimum length is stored as a positive value,
        // the left‑justify flag is kept separately.
        assertEquals("Minimum length should be 5 (absolute value of -5)", 5, fi.getMinLength());
    }
}
