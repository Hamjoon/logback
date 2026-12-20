package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Parser_compile_1_STest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly creates a converter
     * chain from a simple pattern and that the supplied {@link DynamicConverter}
     * is invoked during conversion.
     */
    @Test
    public void testCompile() {
        // --- 1. Build a parser for a pattern that contains a single custom conversion word ---
        Parser<Object> parser = new Parser<Object>("%test");
        // The parse method returns a Parser.Node<E>. Use the generic form.
        Parser.Node<Object> top = parser.parse();

        // --- 2. Prepare a converter map that supplies a test DynamicConverter for the word "test" ---
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();
        converterMap.put("test", TestDynamicConverter::new);

        // --- 3. Compile the node tree into a converter chain ---
        Converter<Object> head = parser.compile(top, converterMap);

        // --- 4. The head of the chain must be our TestDynamicConverter instance ---
        assertNotNull("Compiled converter chain must not be null", head);
        assertTrue("Head of the chain should be an instance of TestDynamicConverter",
                head instanceof TestDynamicConverter);

        // --- 5. Converting any event should yield the constant string defined in the test converter ---
        Object dummyEvent = new Object();
        String result = head.convert(dummyEvent);
        assertEquals("Converter should return the constant value supplied by TestDynamicConverter",
                "testValue", result);
    }

    /**
     * Simple {@link DynamicConverter} used only for the test.
     * It returns a constant string irrespective of the supplied event.
     */
    public static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "testValue";
        }
    }
}
