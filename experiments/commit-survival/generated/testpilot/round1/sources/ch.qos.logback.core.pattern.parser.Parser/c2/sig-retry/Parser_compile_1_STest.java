package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Parser_compile_1_STest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly instantiates a
     * user‑provided converter class and returns it as the head of the converter
     * chain.
     */
    @Test
    public void testCompile() {
        // Arrange – a simple parser, a custom converter mapping and a pattern that uses it.
        Parser<Object> parser = new Parser<>("%myc");
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("myc", MyConverter.class.getName());

        // The pattern "%myc" should be parsed into a single node that refers to the
        // "myc" converter.
        Node top = parser.parse();

        // Act – compile the node tree into a converter chain.
        Converter<Object> head = parser.compile(top, converterMap);

        // Assert – the head must be an instance of the custom converter and there must be
        // no further converters in the chain (since the pattern contains only one conversion).
        assertNotNull("Compiled converter chain must not be null", head);
        assertTrue("Head of the chain should be an instance of MyConverter",
                head instanceof MyConverter);
        assertNull("There should be no next converter in the chain", head.getNext());
    }

    /**
     * A minimal custom converter used only for the purpose of this test.
     * It simply returns a constant string.
     */
    public static class MyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "myConverterResult";
        }
    }
}
