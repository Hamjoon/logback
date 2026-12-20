package ch.qos.logback.core.pattern.parser;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link Compiler#createConverter(SimpleKeywordNode)}.
 */
public class Compiler_createConverter_2_SBDTest {

    /**
     * A minimal {@link DynamicConverter} implementation used only for the test.
     */
    public static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "test";
        }
    }

    @Test
    public void testCreateConverter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a Compiler instance with a mock Context.
        // -----------------------------------------------------------------
        // Compiler's public constructor requires a Node and a Map.  For the
        // purpose of this test we can safely pass {@code null} for the Node
        // and an empty map for the initial converter map.
        Compiler compiler = new Compiler(null, new HashMap<>());

        Context mockContext = Mockito.mock(Context.class);
        compiler.setContext(mockContext);

        // -----------------------------------------------------------------
        // 2. Inject a converterMap that maps a keyword to the TestConverter class.
        // -----------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("myKeyword", TestConverter.class.getName());

        // The field inside Compiler is named "converterMap".  Use reflection to set it.
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // -----------------------------------------------------------------
        // 3. Mock a SimpleKeywordNode that returns the registered keyword.
        // -----------------------------------------------------------------
        SimpleKeywordNode kn = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(kn.getValue()).thenReturn("myKeyword");

        // -----------------------------------------------------------------
        // 4. Call the package‑private method and verify the result.
        // -----------------------------------------------------------------
        DynamicConverter<Object> converter = compiler.createConverter(kn);

        assertNotNull("Converter should not be null", converter);
        assertTrue("Converter should be an instance of TestConverter",
                converter instanceof TestConverter);
    }
}
