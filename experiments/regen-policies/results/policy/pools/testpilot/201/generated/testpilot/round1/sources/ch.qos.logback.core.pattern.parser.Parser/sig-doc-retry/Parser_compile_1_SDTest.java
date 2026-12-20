package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Parser_compile_1_SDTest {

    @Test
    public void testCompile() {
        // 1. Build a parser for a simple pattern that contains a single conversion word.
        Parser parser = new Parser("%msg");

        // 2. Parse the pattern – this yields the head node of a linked list of Node objects.
        Node top = parser.parse();
        assertNotNull("Parser should return a non‑null node", top);

        // 3. Prepare a converter map that supplies a custom DynamicConverter for the "msg" keyword.
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();
        converterMap.put("msg", () -> new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "TEST";
            }
        });

        // 4. Compile the node chain into a converter chain.
        @SuppressWarnings("unchecked")
        Converter<Object> head = parser.compile(top, converterMap);

        // 5. Verify that the compilation produced a non‑null head converter.
        assertNotNull("Compiled converter chain should not be null", head);

        // 6. The head should be the DynamicConverter we supplied (or a subclass thereof).
        assertTrue("Head converter should be a DynamicConverter",
                head instanceof DynamicConverter);

        // 7. Exercise the converter to ensure it returns the expected value.
        String result = head.convert(new Object());
        assertEquals("DynamicConverter should produce the supplied string", "TEST", result);
    }
}
