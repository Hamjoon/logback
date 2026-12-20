package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_SDTest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly instantiates a
     * converter supplied via the converter map and that the resulting chain
     * contains only that converter when the pattern consists of a single
     * conversion word.
     */
    @Test
    public void testCompile() {
        // --- arrange ---------------------------------------------------------
        // pattern that uses a custom conversion word "test"
        Parser<Object> parser = new Parser<Object>("%test");

        // map the conversion word "test" to our dummy converter class
        Map<String, String> converterMap = new HashMap<String, String>();
        converterMap.put("test", DummyConverter.class.getName());

        // --- act -------------------------------------------------------------
        // parse the pattern and compile the resulting node chain in one step
        Converter<Object> head = parser.compile(parser.parse(), converterMap);

        // --- assert ----------------------------------------------------------
        assertNotNull("The compiled converter chain must not be null", head);
        assertEquals("The head of the chain must be an instance of DummyConverter",
                DummyConverter.class, head.getClass());
        assertNull("There should be no further converters in the chain", head.getNext());
    }

    /**
     * A minimal converter used only for the purpose of this test. It simply
     * returns a constant string when {@code convert} is invoked.
     */
    public static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }
}
