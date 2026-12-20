package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

/**
 * Tests for {@link Compiler#createCompositeConverter(ch.qos.logback.core.pattern.parser.CompositeNode)}.
 */
public class Compiler_createCompositeConverter_3_SBTest {

    /**
     * A minimal composite converter used only for instantiation verification.
     */
    public static class MyCompositeConverter<E> extends CompositeConverter<E> {
        @Override
        protected String transform(E event, String in) {
            return in; // no transformation needed for the test
        }
    }

    /**
     * Subclass of {@link Compiler} that records the last error message passed to {@code addError}.
     */
    public static class TestableCompiler extends Compiler<Object> {
        String lastErrorMessage = null;

        public TestableCompiler() {
            // Compiler requires a Node and a Map in its constructor.
            // We can safely pass a mock Node and an empty map because the test
            // will replace the internal converterMap via reflection.
            super(Mockito.mock(Node.class), new HashMap<>());
        }

        @Override
        public void addError(String msg) {
            lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable t) {
            lastErrorMessage = msg;
        }
    }

    @Test
    public void testCreateCompositeConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful creation when the keyword is registered
        // --------------------------------------------------------------------
        // Create a Compiler instance – the constructor needs a Node and a Map.
        Node<Object> dummyNode = Mockito.mock(Node.class);
        Compiler<Object> compiler = new Compiler<>(dummyNode, new HashMap<>());

        // Populate the private converterMap field via reflection
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("myKeyword", MyCompositeConverter.class.getName());
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // Mock a CompositeNode that returns the registered keyword
        CompositeNode goodNode = Mockito.mock(CompositeNode.class);
        Mockito.when(goodNode.getValue()).thenReturn("myKeyword");

        // Invoke the method under test
        CompositeConverter<?> result = compiler.createCompositeConverter(goodNode);

        // Verify that a non‑null instance of the expected class is returned
        assertNotNull("CompositeConverter should be created for a known keyword", result);
        assertTrue("Returned converter should be an instance of MyCompositeConverter",
                result instanceof MyCompositeConverter);

        // --------------------------------------------------------------------
        // 2. Failure path – keyword not registered, error should be recorded
        // --------------------------------------------------------------------
        TestableCompiler errorCompiler = new TestableCompiler();

        // Re‑use the same converterMap (still contains only "myKeyword")
        mapField.set(errorCompiler, converterMap);

        // Mock a CompositeNode that returns an unknown keyword
        CompositeNode badNode = Mockito.mock(CompositeNode.class);
        Mockito.when(badNode.getValue()).thenReturn("unknownKeyword");

        // Invoke the method – it should return null
        CompositeConverter<?> nullResult = errorCompiler.createCompositeConverter(badNode);
        assertNull("CompositeConverter should be null for an unknown keyword", nullResult);

        // Verify that an appropriate error message was recorded
        assertNotNull("An error message should have been recorded", errorCompiler.lastErrorMessage);
        assertThat(errorCompiler.lastErrorMessage,
                containsString("There is no conversion class registered for composite conversion word"));
    }
}
