package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_SBDTest {

    /**
     * Verifies that {@link Compiler#createCompositeConverter(CompositeNode)} returns a
     * correctly instantiated {@link CompositeConverter} when the keyword is registered
     * and returns {@code null} while logging an error when the keyword is unknown.
     */
    @Test
    public void testCreateCompositeConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Prepare a concrete Compiler instance (spied so we can verify
        //     protected addError calls) and inject a simple converter map.
        // --------------------------------------------------------------------
        // a dummy Node – the real implementation is not needed for this test
        @SuppressWarnings("unchecked")
        Node<Object> dummyNode = Mockito.mock(Node.class);

        // start with an empty map; we will inject the real one via reflection
        Compiler<Object> rawCompiler = new Compiler<Object>(dummyNode, new HashMap<>()) {
            // expose the protected ContextAwareBase#setContext for the test
            @Override
            public void setContext(Context context) {
                super.setContext(context);
            }
        };
        Compiler<Object> compiler = Mockito.spy(rawCompiler);

        // a dummy Context – only needed because Compiler extends ContextAwareBase
        Context dummyContext = Mockito.mock(Context.class);
        compiler.setContext(dummyContext);

        // map keyword -> fully‑qualified class name of a test CompositeConverter
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("myKey", TestCompositeConverter.class.getName());

        // the field used by the method is called “converterMap” in the source comment.
        // Use reflection to set it (it may be private or package‑private).
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // --------------------------------------------------------------------
        // 2️⃣  Mock a CompositeNode that returns the registered keyword.
        // --------------------------------------------------------------------
        CompositeNode knownNode = Mockito.mock(CompositeNode.class);
        Mockito.when(knownNode.getValue()).thenReturn("myKey");

        // --------------------------------------------------------------------
        // 3️⃣  Invoke the method – it should return an instance of our test class.
        // --------------------------------------------------------------------
        CompositeConverter<?> result = compiler.createCompositeConverter(knownNode);
        assertNotNull("Converter should be created for a known keyword", result);
        assertTrue("Returned converter must be an instance of TestCompositeConverter",
                result instanceof TestCompositeConverter);

        // --------------------------------------------------------------------
        // 4️⃣  Now test the error path: an unknown keyword.
        // --------------------------------------------------------------------
        CompositeNode unknownNode = Mockito.mock(CompositeNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknownKey");

        CompositeConverter<?> nullResult = compiler.createCompositeConverter(unknownNode);
        assertNull("Converter should be null for an unknown keyword", nullResult);

        // Verify that the protected addError method was called with the expected message.
        Mockito.verify(compiler).addError(
                Mockito.contains("There is no conversion class registered for composite conversion word"),
                Mockito.isNull());
    }

    /**
     * Minimal concrete CompositeConverter used only for the positive test case.
     */
    public static class TestCompositeConverter<E> extends CompositeConverter<E> {
        @Override
        protected String transform(E event, String in) {
            // No transformation needed for the test – simply return the input.
            return in;
        }
    }
}
