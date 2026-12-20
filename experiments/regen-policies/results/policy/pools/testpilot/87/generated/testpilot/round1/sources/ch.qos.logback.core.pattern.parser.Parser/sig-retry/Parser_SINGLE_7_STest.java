package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_STest {

    @Test
    public void testSINGLE() throws Exception {
        // 1. Literal pattern – SINGLE() should return a LiteralNode containing the exact text.
        Parser literalParser = new Parser("Hello World");
        // The public API of Parser returns a Node (the concrete type is a private inner class).
        Parser.Node literalNode = literalParser.SINGLE();

        // Verify that the concrete class name corresponds to a LiteralNode.
        assertEquals("LiteralNode", literalNode.getClass().getSimpleName());

        // The getLiteral() method is public on the concrete class, so we can invoke it via reflection.
        Method getLiteralMethod = literalNode.getClass().getMethod("getLiteral");
        String literal = (String) getLiteralMethod.invoke(literalNode);
        assertEquals("Hello World", literal);

        // 2. Conversion pattern – SINGLE() should return a ConverterNode.
        Parser converterParser = new Parser("%msg");
        Parser.Node converterNode = converterParser.SINGLE();

        // Verify that the concrete class name corresponds to a ConverterNode.
        assertEquals("ConverterNode", converterNode.getClass().getSimpleName());

        // The getConverter() method is public on the concrete class; invoke it via reflection.
        Method getConverterMethod = converterNode.getClass().getMethod("getConverter");
        Object converter = getConverterMethod.invoke(converterNode);
        assertNotNull("Converter should have been instantiated", converter);
    }
}
