package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_parse_1_SBTest {

    @Test
    public void testParse() throws ScanException {
        // 1. When the input string is empty the parser should produce a null Node
        Node emptyNode = Parser.parse("");
        assertNull("Parsing an empty pattern should return null", emptyNode);

        // 2. When the input string contains characters the parser should return a non‑null Node
        Node nonEmptyNode = Parser.parse("hello");
        assertNotNull("Parsing a non‑empty pattern should return a Node", nonEmptyNode);
    }
}
