package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_C_6_SBTest {

    @Test
    public void testC() throws ScanException {
        // ----------- SIMPLE_KEYWORD case (e.g. %msg) -----------
        Parser simpleParser = new Parser();
        Parser.Node simpleRoot = simpleParser.parse("%msg");
        // The root should have exactly one child – the FormattingNode produced by C()
        assertEquals("Root should contain one child for simple keyword", 1, simpleRoot.getNumberOfChildren());
        Parser.Node simpleChild = simpleRoot.getChildAt(0);
        assertTrue("Child should be a FormattingNode", simpleChild instanceof Parser.FormattingNode);
        Parser.FormattingNode simpleFmt = (Parser.FormattingNode) simpleChild;
        // For a simple keyword the converter class is IdentityCompositeConverter
        assertEquals("Converter for simple keyword should be IdentityCompositeConverter",
                IdentityCompositeConverter.class, simpleFmt.getConverterClass());

        // ----------- COMPOSITE_KEYWORD case (e.g. %replace) -----------
        Parser compositeParser = new Parser();
        // The replace composite takes a nested pattern and two arguments
        Parser.Node compositeRoot = compositeParser.parse("%replace(%msg){'foo','bar'}");
        assertEquals("Root should contain one child for composite keyword", 1, compositeRoot.getNumberOfChildren());
        Parser.Node compositeChild = compositeRoot.getChildAt(0);
        assertTrue("Child should be a FormattingNode", compositeChild instanceof Parser.FormattingNode);
        Parser.FormattingNode compositeFmt = (Parser.FormattingNode) compositeChild;
        // For the replace composite the converter class is ReplacingCompositeConverter
        assertEquals("Converter for composite keyword should be ReplacingCompositeConverter",
                ReplacingCompositeConverter.class, compositeFmt.getConverterClass());
    }
}
