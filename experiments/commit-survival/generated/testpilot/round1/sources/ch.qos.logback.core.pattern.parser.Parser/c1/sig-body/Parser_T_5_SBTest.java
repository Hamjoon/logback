package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    @Test
    public void testT() throws Exception {
        /* -------------------------------------------------
         * 1. Literal token – pattern without any '%' sign.
         * ------------------------------------------------- */
        Parser literalParser = new Parser("hello");
        Parser.Node literalNode = literalParser.T();

        // Node type must be LITERAL
        Field typeField = literalNode.getClass().getDeclaredField("type");
        typeField.setAccessible(true);
        int literalType = (int) typeField.get(literalNode);
        assertEquals(Parser.Node.LITERAL, literalType);

        // Node value must be the original literal string
        Field valueField = literalNode.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        Object literalValue = valueField.get(literalNode);
        assertEquals("hello", literalValue);

        /* -------------------------------------------------
         * 2. Percent with a format modifier – e.g. "%5msg".
         * ------------------------------------------------- */
        Parser fmtParser = new Parser("%5msg");
        Parser.Node fmtNode = fmtParser.T();

        // The node returned for a '%' token is a FormattingNode
        assertTrue("Node should be a FormattingNode", fmtNode instanceof Parser.FormattingNode);

        // The FormattingNode must have a non‑null FormatInfo with min length 5
        Method getFormatInfo = fmtNode.getClass().getMethod("getFormatInfo");
        FormatInfo fmtInfo = (FormatInfo) getFormatInfo.invoke(fmtNode);
        assertNotNull("FormatInfo must be set when a format modifier is present", fmtInfo);
        assertEquals("Min length should be the value from the format modifier", 5, fmtInfo.getMinLength());

        /* -------------------------------------------------
         * 3. Percent without a format modifier – e.g. "%msg".
         * ------------------------------------------------- */
        Parser simpleParser = new Parser("%msg");
        Parser.Node simpleNode = simpleParser.T();

        // Still a FormattingNode, but without any FormatInfo attached
        assertTrue("Node should be a FormattingNode", simpleNode instanceof Parser.FormattingNode);
        FormatInfo simpleInfo = (FormatInfo) getFormatInfo.invoke(simpleNode);
        assertNull("FormatInfo must be null when no format modifier is present", simpleInfo);
    }
}
