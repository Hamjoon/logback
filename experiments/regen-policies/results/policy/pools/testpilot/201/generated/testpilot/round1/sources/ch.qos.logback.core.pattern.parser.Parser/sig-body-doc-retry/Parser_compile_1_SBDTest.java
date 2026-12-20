package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_SBDTest {

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void testCompile() {
        // Arrange: create a parser with a simple literal pattern.
        Parser parser = new Parser(new ContextBase());
        parser.setPattern("Hello");               // pattern contains only literal text
        Node top = parser.parse();                 // parse into a node tree

        // No custom converters are needed for a literal‑only pattern.
        Map<String, Supplier<DynamicConverter>> emptyConverterMap = Collections.emptyMap();

        // Act: compile the node tree into a converter chain.
        Converter converter = parser.compile(top, emptyConverterMap);

        // Assert: the converter should output the literal text unchanged.
        Object dummyEvent = new Object();          // the event is irrelevant for literals
        String result = (String) converter.convert(dummyEvent);
        assertEquals("Hello", result);
    }
}
