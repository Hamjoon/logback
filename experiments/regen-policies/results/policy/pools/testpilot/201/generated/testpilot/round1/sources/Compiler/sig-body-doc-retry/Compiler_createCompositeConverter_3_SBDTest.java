package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link Compiler#createCompositeConverter(CompositeNode)}.
 *
 * <p>The original test failed because {@link Compiler} does not have a no‑arg
 * constructor and because {@link LiteralConverter} in the version of Logback
 * used by the kata requires a {@code String} argument. Both problems are
 * solved by providing an explicit constructor in the test subclass and by
 * supplying a suitable {@code Supplier} for the “bad” keyword.</p>
 */
public class Compiler_createCompositeConverter_3_SBDTest {

    /**
     * A minimal {@link CompositeConverter} implementation used only for testing.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for the test – just return the input.
            return in;
        }
    }

    /**
     * Concrete subclass of {@link Compiler} that exposes the protected
     * {@code createCompositeConverter} method for testing.
     *
     * <p>The superclass requires a {@code Node} and a {@code Map} in its
     * constructor, so we provide a simple constructor that forwards a {@code null}
     * node and an empty map. The map will be replaced via reflection in the test
     * itself.</p>
     */
    private static class TestCompiler extends Compiler<Object> {
        TestCompiler() {
            super(null, new HashMap<>());
        }

        @Override
        public CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
            return super.createCompositeConverter(cn);
        }
    }

    @Test
    public void testCreateCompositeConverter() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a Compiler instance with a custom converter map
        // --------------------------------------------------------------------
        TestCompiler compiler = Mockito.spy(new TestCompiler());

        // Build a map that mimics the internal 'converterMap' used by Compiler
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();

        // 1) a correct CompositeConverter supplier
        converterMap.put("good", (Supplier<DynamicConverter>) TestCompositeConverter::new);

        // 2) a supplier that returns a non‑CompositeConverter (to trigger ClassCastException)
        //    LiteralConverter in this Logback version needs a String argument.
        converterMap.put("bad", (Supplier<DynamicConverter>) () -> new LiteralConverter<Object>("dummy"));

        // Inject the map via reflection (the field name in the source is 'converterMap')
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // --------------------------------------------------------------------
        // 1) Successful creation – keyword present and returns a CompositeConverter
        // --------------------------------------------------------------------
        CompositeNode goodNode = Mockito.mock(CompositeNode.class);
        Mockito.when(goodNode.getValue()).thenReturn("good");

        CompositeConverter<Object> goodResult = compiler.createCompositeConverter(goodNode);
        assertNotNull("Expected a non‑null converter for keyword 'good'", goodResult);
        assertThat(goodResult, instanceOf(TestCompositeConverter.class));

        // No error should have been recorded for the successful case
        Mockito.verify(compiler, Mockito.never())
                .addError(Mockito.anyString(), Mockito.any(Throwable.class));
        Mockito.verify(compiler, Mockito.never())
                .addError(Mockito.anyString());

        // Reset interactions before the next scenario
        Mockito.reset(compiler);

        // --------------------------------------------------------------------
        // 2) ClassCastException – supplier returns a wrong type
        // --------------------------------------------------------------------
        CompositeNode badNode = Mockito.mock(CompositeNode.class);
        Mockito.when(badNode.getValue()).thenReturn("bad");

        CompositeConverter<Object> badResult = compiler.createCompositeConverter(badNode);
        assertNull("Expected null when the supplier does not produce a CompositeConverter", badResult);

        // Verify that the appropriate error message was added
        Mockito.verify(compiler).addError(
                Mockito.matches("Failed to cast as CompositeConverter for keyword \\[bad\\]"),
                Mockito.any(ClassCastException.class));

        // --------------------------------------------------------------------
        // 3) Unknown keyword – no supplier registered
        // --------------------------------------------------------------------
        CompositeNode unknownNode = Mockito.mock(CompositeNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        CompositeConverter<Object> unknownResult = compiler.createCompositeConverter(unknownNode);
        assertNull("Expected null for an unknown conversion keyword", unknownResult);

        // Verify that the correct error message for missing registration was added
        Mockito.verify(compiler).addError(
                Mockito.matches("There is no conversion class registered for composite conversion word \\[unknown\\]"));
    }
}
