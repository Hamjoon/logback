package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_SBTest {

    @Test
    public void testCompile() throws ScanException {
        // Arrange: create a parser for a simple pattern and a minimal context
        Parser<Object> parser = new Parser<Object>("%msg");
        parser.setContext(new ContextBase());

        // Act: parse the pattern into a node tree and compile it
        Node top = parser.parse();
        Map<String, String> converterMap = new HashMap<>();
        Converter<Object> converter = parser.compile(top, converterMap);

        // Assert: the compilation must succeed and produce a non‑null converter
        assertNotNull("Compiled converter should not be null", converter);
        // The simple pattern yields a single converter – its next reference must be null
        assertNull("The next converter in the chain should be null for a single token", converter.getNext());
        // The concrete class for %msg is MessageConverter (or a subclass); verify by name
        String className = converter.getClass().getSimpleName();
        assertTrue("Converter class name should indicate a message converter, got: " + className,
                className.toLowerCase().contains("message"));
    }
}
