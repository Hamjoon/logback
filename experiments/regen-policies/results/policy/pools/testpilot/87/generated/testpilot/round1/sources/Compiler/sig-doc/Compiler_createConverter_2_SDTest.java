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
     * so we can inject a test mapping.
     */
    public static class TestCompiler extends Compiler {
        public TestCompiler() {
            super();
        }

        public void addMapping(String keyword, String className) {
            this.converterMap.put(keyword, className);
        }
    }

    @Test
    public void testCreateConverter() {
        // ----- arrange -------------------------------------------------------
        TestCompiler compiler = new TestCompiler();
        // register a dummy converter for the keyword "mykw"
        compiler.addMapping("mykw", MyConverter.class.getName());

        List<String> options = Collections.singletonList("opt1");
        SimpleKeywordNode kn = new SimpleKeywordNode("mykw", options);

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
