package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_SBTest {

    /**
     * Tests {@link Compiler#createCompositeConverter(CompositeNode)} for the
     * two relevant branches:
     * <ul>
     *   <li>when a supplier for the keyword exists and returns a {@link CompositeConverter}</li>
     *   <li>when no supplier is registered for the keyword (error path)</li>
     * </ul>
     */
    @Test
    public void testCreateCompositeConverter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a Compiler instance and inject a custom converterMap
        // -----------------------------------------------------------------
        // Compiler's constructor requires a Node (can be null for the test) and an initial map.
        Compiler<Object> compiler = Mockito.spy(new Compiler<>(null, new HashMap<>()));

        // map: keyword -> supplier of a CompositeConverter
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();
        converterMap.put("myKeyword", MyCompositeConverter::new);

        // the field in Compiler is named "converterMap" (package‑private)
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // -----------------------------------------------------------------
        // 2. SUCCESS case – keyword is present in the map
        // -----------------------------------------------------------------
        CompositeNode successNode = Mockito.mock(CompositeNode.class);
        Mockito.when(successNode.getValue()).thenReturn("myKeyword");

        CompositeConverter<?> successResult = compiler.createCompositeConverter(successNode);
        assertNotNull("Expected a non‑null CompositeConverter when keyword is registered", successResult);
        assertTrue("Returned converter should be an instance of MyCompositeConverter",
                successResult instanceof MyCompositeConverter);

        // -----------------------------------------------------------------
        // 3. FAILURE case – keyword is NOT present in the map
        // -----------------------------------------------------------------
        CompositeNode failureNode = Mockito.mock(CompositeNode.class);
        Mockito.when(failureNode.getValue()).thenReturn("unknownKeyword");

        CompositeConverter<?> failureResult = compiler.createCompositeConverter(failureNode);
        assertNull("Expected null when no supplier is registered for the keyword", failureResult);

        // Verify that an error was reported via addError(...)
        Mockito.verify(compiler).addError(
                Mockito.contains("There is no conversion class registered for composite conversion word [unknownKeyword]"));
    }

    /**
     * Minimal concrete CompositeConverter used for the test.
     */
    private static class MyCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for the test – return null.
            return null;
        }
    }
}
