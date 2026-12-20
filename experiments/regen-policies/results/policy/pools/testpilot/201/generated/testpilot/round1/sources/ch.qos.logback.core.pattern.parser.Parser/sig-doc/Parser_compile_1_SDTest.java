package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class Parser_compile_1_SDTest {

    @Test
    public void testCompile() {
        // 1. Build a parser for a simple pattern that contains a single conversion word.
        Parser parser = new Parser("%msg");

        // 2. Parse the pattern – this yields a linked list of Node objects.
        List<Node> nodeList = parser.parse();
        assertFalse("Parser should return at least one node", nodeList.isEmpty());

        // 3. The first node in the list is the entry point for compilation.
        Node top = nodeList.get(0);

        // 4. Prepare a converter map that supplies a custom DynamicConverter for the "msg" keyword.
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();
        converterMap.put("msg", () -> new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "TEST";
            }
        });

        // 5. Compile the node chain into a converter chain.
        @SuppressWarnings("unchecked")
        Converter<Object> head = parser.compile(top, converterMap);

        // 6. Verify that the compilation produced a non‑null head converter.
        assertNotNull("Compiled converter chain should not be null", head);

        // 7. The head should be the DynamicConverter we supplied (or a subclass thereof).
        assertTrue("Head converter should be a DynamicConverter",
                head instanceof DynamicConverter);

        // 8. Exercise the converter to ensure it returns the expected value.
        String result = head.convert(new Object());
        assertEquals("DynamicConverter should produce the supplied string", "TEST", result);
    }
}
