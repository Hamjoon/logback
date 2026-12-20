package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Compiler;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createCompositeConverter_3_SDTest {

    /**
     * Verify that {@link Compiler#createCompositeConverter(CompositeNode)} correctly
     * creates a registered {@link CompositeConverter}, sets its context, name and
     * options.
     */
    @Test
    public void testCreateCompositeConverter() {
        // ----- arrange -------------------------------------------------------
        Compiler compiler = new Compiler();
        ContextBase ctx = new ContextBase();
        compiler.setContext(ctx);

        // register a dummy composite converter under the name "myConv"
        compiler.addCompositeConverter("myConv", MyCompositeConverter.class);

        // build a CompositeNode that refers to the registered converter
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        CompositeNode node = new CompositeNode(0, "myConv", options);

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
        protected String transform(Object event) {
            // No transformation needed for the test – return a constant.
            return "myConvResult";
        }
    }
}
