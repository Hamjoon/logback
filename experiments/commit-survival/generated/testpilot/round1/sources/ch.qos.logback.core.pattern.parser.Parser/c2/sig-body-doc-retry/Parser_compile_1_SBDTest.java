package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Parser_compile_1_SBDTest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly creates a converter
     * instance for a user‑defined conversion word.
     */
    @Test
    public void testCompile() {
        // --- arrange ---------------------------------------------------------
        // a simple custom converter that always returns the constant string "test"
        class TestConverter extends Converter<Object> {
            @Override
            public String convert(Object event) {
                return "test";
            }
        }

        // map the conversion word "foo" to the fully‑qualified name of TestConverter
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("foo", TestConverter.class.getName());

        // create a parser for the pattern "%foo"
        Parser parser = new Parser("%foo");
        // give the parser a (mock) context – required for the compile step
        Context mockContext = Mockito.mock(Context.class);
        parser.setContext(mockContext);

        // parse the pattern; the parser builds a linked list of Node objects
        parser.parse();
        // the first node in the list is the head of the chain we will compile
        Parser.Node top = parser.getNodeList().get(0);

        // --- act -------------------------------------------------------------
        Converter<Object> result = parser.compile(top, converterMap);

        // --- assert ----------------------------------------------------------
        // the resulting converter should be an instance of our TestConverter
        assertNotNull("Compiled converter must not be null", result);
        assertTrue("Compiled converter should be an instance of TestConverter",
                result instanceof TestConverter);

        // invoking convert on the compiled converter must yield the expected constant
        String converted = result.convert(new Object());
        assertEquals("Converter should return the constant string defined in TestConverter",
                "test", converted);
    }
}
