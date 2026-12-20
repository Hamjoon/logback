package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_SBTest {

    @Test
    public void testParse() throws ScanException {
        // An empty pattern results in an empty token list.
        // According to the implementation, parse() should return null in this case.
        Parser parser = new Parser("");
        assertNull("Parser.parse() should return null when the token list is empty", parser.parse());
    }
}
