package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_Eopt_4_STest {

    @Test
    public void testEopt() throws ScanException {
        // --------------------------------------------------------------------
        // 1) Pattern that contains an explicit format option: "%-5.10c"
        //    Expected: left‑pad = true, min = 5, max = 10
        // --------------------------------------------------------------------
        Parser parserWithOption = new Parser("%-5.10c");
        // The parser expects to be positioned *after* the leading '%' before
        // parsing the optional format.  The first call to nextToken() consumes
        // the '%' character.
        parserWithOption.nextToken(); // consume '%'
        Object optNode1 = parserWithOption.Eopt();

        assertNotNull("Eopt should return a non‑null object when a format option is present", optNode1);
        assertTrue("Returned object should be an instance of FormatInfo", optNode1 instanceof FormatInfo);
        FormatInfo fmtInfo1 = (FormatInfo) optNode1;
        assertTrue("leftPad flag should be true for \"-\" prefix", fmtInfo1.isLeftPad());
        assertEquals("Minimum width should be parsed as 5", 5, fmtInfo1.getMin());
        assertEquals("Maximum width should be parsed as 10", 10, fmtInfo1.getMax());

        // --------------------------------------------------------------------
        // 2) Pattern without any format option: "%c"
        //    Expected: Eopt returns null (no optional format information)
        // --------------------------------------------------------------------
        Parser parserWithoutOption = new Parser("%c");
        parserWithoutOption.nextToken(); // consume '%'
        Object optNode2 = parserWithoutOption.Eopt();

        assertNull("Eopt should return null when no format option is present", optNode2);
    }
}
