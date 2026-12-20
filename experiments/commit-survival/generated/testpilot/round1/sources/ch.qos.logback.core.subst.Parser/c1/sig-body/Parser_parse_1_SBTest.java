package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_SBTest {

    @Test
    public void testParse() throws ScanException {
        // 1. When the input pattern is empty the parser should return null
        Parser emptyParser = new Parser("");
        assertNull("Parsing an empty pattern must return null", emptyParser.parse());

        // 2. When the input pattern contains at least one token the parser must return a non‑null Node
        Parser nonEmptyParser = new Parser("Hello %msg");
        Node resultNode = nonEmptyParser.parse();
        assertNotNull("Parsing a non‑empty pattern must return a Node", resultNode);
        assertTrue("Result should be an instance of Node", resultNode instanceof Node);
    }
}
