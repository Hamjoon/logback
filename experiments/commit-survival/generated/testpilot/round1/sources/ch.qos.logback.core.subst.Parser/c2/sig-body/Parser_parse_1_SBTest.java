package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_SBTest {

    @Test
    public void testParse() throws ScanException {
        // An empty pattern should result in an empty token list,
        // causing Parser.parse() to return null as per its contract.
        Parser parser = new Parser("");
        assertNull("Parser.parse() should return null for empty input", parser.parse());
    }
}
