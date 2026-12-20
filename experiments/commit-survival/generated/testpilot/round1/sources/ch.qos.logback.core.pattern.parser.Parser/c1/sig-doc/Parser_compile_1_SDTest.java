package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_SDTest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly instantiates a
     * user‑provided converter class when the conversion word is present in the
     * supplied {@code converterMap}.
     */
    @Test
    public void testCompile() {
        // ------------------------------------------------------------
        // 1. Prepare a parser and a simple pattern that uses a custom word
        // ------------------------------------------------------------
        Parser parser = new Parser();
        // Parser extends ContextAwareBase, but we still set a dummy context to avoid
        // potential NPEs inside the implementation.
        parser.setContext(new ContextAwareBase());

        String pattern = "%my";
        Node top = parser.parse(pattern);
        assertNotNull("Parsed node tree must not be null", top);

        // ------------------------------------------------------------
        // 2. Register a custom converter class under the word "my"
        // ------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("my", MyConverter.class.getName());

        // ------------------------------------------------------------
        // 3. Compile the node tree
        // ------------------------------------------------------------
        Converter<Object> head = parser.compile(top, converterMap);
        assertNotNull("Compiled converter chain must not be null", head);

        // ------------------------------------------------------------
        // 4. Verify that the head of the chain is an instance of MyConverter
        // ------------------------------------------------------------
        assertTrue("Head of the chain should be an instance of MyConverter",
                head instanceof MyConverter);

        // The pattern contains only one conversion word, therefore the chain
        // must consist of a single element.
        assertNull("There should be no next converter in the chain", head.getNext());
    }

    /**
     * Simple custom converter used only for this test. It returns a constant
     * string so that we can easily recognise it if needed.
     */
    public static class MyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "my";
        }
    }
}
