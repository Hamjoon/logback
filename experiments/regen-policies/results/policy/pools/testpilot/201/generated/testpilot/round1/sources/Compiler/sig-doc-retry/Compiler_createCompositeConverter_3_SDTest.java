package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link Compiler#createCompositeConverter(CompositeNode)}.
 */
public class Compiler_createCompositeConverter_3_SDTest {

    /**
     * Verify that {@link Compiler#createCompositeConverter(CompositeNode)} correctly
     * creates a registered {@link CompositeConverter}, sets its context, name and
     * options.
     */
    @Test
    public void testCreateCompositeConverter() {
        // ----- arrange -------------------------------------------------------
        TestCompiler compiler = new TestCompiler();
        ContextBase ctx = new ContextBase();
        compiler.setContext(ctx);

        // register a dummy composite converter under the name "myConv"
        compiler.registerComposite("myConv", MyCompositeConverter.class);

        // build a CompositeNode that refers to the registered converter
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        CompositeNode node = new CompositeNode("myConv", options);

        // ----- act -----------------------------------------------------------
        CompositeConverter<Object> result = compiler.createCompositeConverter(node);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Converter should not be null", result);
        assertThat(result, instanceOf(MyCompositeConverter.class));

        // the converter must have received the same context as the compiler
        assertSame("Context should be propagated", ctx, result.getContext());

        // the name stored in the converter must match the node name
        assertEquals("Converter name must be set", "myConv", result.getName());

        // the first option must be the one we supplied
        assertEquals("Option must be transferred", "firstOption", result.getFirstOption());
    }

    /**
     * Simple {@link CompositeConverter} implementation used only for testing.
     */
    public static class MyCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for the test – return a constant.
            return "myConvResult";
        }
    }

    /**
     * Subclass of {@link Compiler} that exposes the protected registration method
     * and provides a no‑arg constructor suitable for the test.
     */
    private static class TestCompiler extends Compiler<Object> {

        TestCompiler() {
            // The real Compiler expects a Node and a rule‑registry map.
            // For the purpose of this unit test they are not used, so we pass
            // null and an empty map.
            super(null, Collections.<String, String>emptyMap());
        }

        /** expose the protected {@code addCompositeConverter} method */
        void registerComposite(String name,
                               Class<? extends CompositeConverter<Object>> clazz) {
            addCompositeConverter(name, clazz);
        }
    }
}
