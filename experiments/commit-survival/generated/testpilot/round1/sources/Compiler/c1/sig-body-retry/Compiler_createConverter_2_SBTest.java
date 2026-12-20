package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createConverter_2_SBTest {

    // A simple DynamicConverter implementation used for the positive test case.
    public static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @Test
    public void testCreateConverter() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a Compiler instance with a custom converter map.
        // --------------------------------------------------------------------
        // Build the map that the Compiler will use to resolve keywords.
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("dummy", DummyConverter.class.getName()); // known keyword

        // The Compiler constructor requires a Node (the root of the parse tree) and
        // the converter map. For this test the Node is irrelevant, so we pass null.
        Compiler compiler = new Compiler(null, converterMap);

        // Set a mock Context (required by ContextAwareBase) to avoid NPEs.
        Context mockContext = Mockito.mock(Context.class);
        compiler.setContext(mockContext);

        // --------------------------------------------------------------------
        // Positive scenario: keyword is registered, instance is created.
        // --------------------------------------------------------------------
        SimpleKeywordNode dummyNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(dummyNode.getValue()).thenReturn("dummy");

        DynamicConverter<?> result = compiler.createConverter(dummyNode);
        assertNotNull("Converter should be created for known keyword", result);
        assertTrue("Created converter should be instance of DummyConverter",
                result instanceof DummyConverter);

        // --------------------------------------------------------------------
        // Negative scenario: keyword is NOT registered, null is returned.
        // --------------------------------------------------------------------
        SimpleKeywordNode unknownNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        DynamicConverter<?> nullResult = compiler.createConverter(unknownNode);
        assertNull("Converter should be null for unknown keyword", nullResult);
    }
}
