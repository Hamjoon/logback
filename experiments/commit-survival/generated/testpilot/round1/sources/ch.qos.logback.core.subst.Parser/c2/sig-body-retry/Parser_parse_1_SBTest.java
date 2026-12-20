package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_parse_1_SBTest {

    @Test
    public void testParse() throws ScanException {
        // An empty token list should result in a null return from parse()
        Parser parser = new Parser(Collections.<Token>emptyList());
        assertNull("Parser.parse() should return null for empty input", parser.parse());
    }
}
