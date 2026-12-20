package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link Compiler#createConverter(SimpleKeywordNode)}.
 */
public class Compiler_createConverter_2_SDTest {

    /**
     * A simple {@link DynamicConverter} used only for the test.
     */
    public static class MyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "my";
        }
    }

    /**
     * Subclass of {@link Compiler} that exposes the protected {@code converterMap}
     * and the {@code createConverter} method so we can inject a test mapping and
     * invoke the method under test.
     */
    public static class TestCompiler extends Compiler<Object> {

        public TestCompiler() {
            // Compiler's constructor requires a Node and a map of keyword → converter class name.
            // For the purpose of this test we can pass {@code null} for the node and an empty map.
            super(null, new HashMap<String, String>());
        }

        /** Helper to add a keyword → converter class mapping. */
        public void addMapping(String keyword, String className) {
            this.converterMap.put(keyword, className);
        }

        /** Expose the protected {@code createConverter} method for the test. */
        public Converter<Object> createConverter(Node<Object> node) {
            return super.createConverter(node);
        }
    }

    @Test
    public void testCreateConverter() {
        // ----- arrange -------------------------------------------------------
        TestCompiler compiler = new TestCompiler();
        // register a dummy converter for the keyword "mykw"
        compiler.addMapping("mykw", MyConverter.class.getName());

        List<String> options = Collections.singletonList("opt1");
        // SimpleKeywordNode expects an int token type followed by the options list.
        // The actual token type value is irrelevant for this test, so we use 0.
        SimpleKeywordNode kn = new SimpleKeywordNode(0, options);

        // ----- act -----------------------------------------------------------
        Converter<?> converter = compiler.createConverter(kn);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Converter should not be null", converter);
        assertThat("Converter should be an instance of MyConverter",
                converter, Matchers.instanceOf(MyConverter.class));

        // verify that the option supplied in the node is correctly stored
        assertEquals("Option should be propagated to the converter",
                "opt1", converter.getFirstOption());
    }
}
