package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createCompositeConverter_3_SBDTest {

    /**
     * A minimal CompositeConverter implementation used only for testing.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            return in; // no transformation needed for the test
        }
    }

    /**
     * A concrete subclass of Compiler that exposes the protected
     * {@code createCompositeConverter} method for testing.
     */
    private static class TestCompiler extends Compiler {
        // expose the method with public visibility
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
        converterMap.put("bad", (Supplier<DynamicConverter>) LiteralConverter::new);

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
