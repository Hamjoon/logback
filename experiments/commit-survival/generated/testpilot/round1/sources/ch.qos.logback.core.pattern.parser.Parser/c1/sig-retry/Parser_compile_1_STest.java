package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_STest {

    @Test
    public void testCompile() throws ScanException {
        // Prepare a simple pattern that uses the "msg" conversion word.
        String pattern = "%msg";

        // Create a parser with the pattern (the constructor expects the pattern string).
        Parser parser = new Parser(pattern);

        // Obtain the parse tree (Node) for the pattern. The parse() method takes no arguments.
        Node top = parser.parse();

        // Supply a converter map that resolves "msg" to IdentityCompositeConverter.
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("msg", IdentityCompositeConverter.class.getName());

        // Compile the node tree into a Converter chain.
        Converter<?> converter = parser.compile(top, converterMap);

        // Verify that a converter was produced.
        assertNotNull("The compiled converter should not be null", converter);

        // The first (and only) converter in the chain should be an IdentityCompositeConverter.
        assertTrue("The compiled converter should be an IdentityCompositeConverter",
                converter instanceof IdentityCompositeConverter);

        // There should be no further converters in the chain for this simple pattern.
        assertNull("There should be no next converter in the chain", converter.getNext());
    }
}
