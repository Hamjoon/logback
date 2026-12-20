package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.parser.ScanException; // added import

public class Parser_compile_1_SBTest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly instantiates a
     * converter supplied via the {@code converterMap}. The test builds a simple
     * pattern that references a custom converter name {@code foo}, registers the
     * converter class in the map and asserts that the compiled converter is an
     * instance of that class.
     */
    @Test
    public void testCompile() throws ScanException { // declared thrown exception
        // ----- 1. define a tiny custom converter ---------------------------------
        class MyConverter extends Converter<Object> {
            @Override
            public String convert(Object event) {
                return "my";
            }
        }

        // ----- 2. prepare the converter map ---------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("foo", MyConverter.class.getName());

        // ----- 3. create a parser for a pattern that uses the custom converter -----
        Parser parser = new Parser("%foo");
        // a Context is required for the internal Compiler; a simple ContextBase is enough
        parser.setContext(new ContextBase());

        // ----- 4. parse the pattern to obtain the top node ------------------------
        Node top = parser.parse();

        // ----- 5. compile the node tree -------------------------------------------
        Converter<Object> compiled = parser.compile(top, converterMap);

        // ----- 6. assertions -------------------------------------------------------
        assertNotNull("Compiled converter must not be null", compiled);
        assertTrue("Compiled converter should be an instance of MyConverter",
                compiled instanceof MyConverter);
    }
}
