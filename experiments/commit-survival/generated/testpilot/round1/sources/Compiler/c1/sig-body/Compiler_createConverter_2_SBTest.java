package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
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
        Compiler compiler = new Compiler();

        // Set a mock Context (required by ContextAwareBase) to avoid NPEs.
        Context mockContext = Mockito.mock(Context.class);
        compiler.setContext(mockContext);

        // Populate the private 'converterMap' field via reflection.
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("dummy", DummyConverter.class.getName()); // known keyword
        // The field name in Compiler is 'converterMap' (package‑private).
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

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
