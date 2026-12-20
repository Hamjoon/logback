package ch.qos.logback.core.pattern.parser;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Compiler#createConverter(SimpleKeywordNode)}.
 */
public class Compiler_createConverter_2_STest {

    /**
     * Verifies that {@code Compiler#createConverter} correctly instantiates a
     * converter class that is registered in the compiler's rule map.
     *
     * <p>The test creates a custom {@code TestConverter} class, registers it
     * under the keyword {@code "test"} by manipulating the private {@code ruleMap}
     * field of {@link Compiler}, and then invokes {@code createConverter} with a
     * mocked {@link SimpleKeywordNode}. The returned object must be an instance
     * of {@code TestConverter} and must have its options correctly set (empty
     * list in this case).</p>
     */
    @Test
    public void testCreateConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a Compiler instance and inject a custom rule map entry.
        // --------------------------------------------------------------------
        Compiler compiler = new Compiler();

        // Use reflection to access the private 'ruleMap' field.
        java.lang.reflect.Field ruleMapField = Compiler.class.getDeclaredField("ruleMap");
        ruleMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> ruleMap = (Map<String, String>) ruleMapField.get(compiler);
        // Register the test keyword with the fully‑qualified name of TestConverter.
        ruleMap.put("test", TestConverter.class.getName());

        // --------------------------------------------------------------------
        // 2. Mock a SimpleKeywordNode that returns the keyword "test" and no options.
        // --------------------------------------------------------------------
        SimpleKeywordNode mockNode = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(mockNode.getKeyword()).thenReturn("test");
        // The parser supplies options as a List<String>. An empty list is fine.
        List<String> emptyOptions = Collections.emptyList();
        Mockito.when(mockNode.getOptions()).thenReturn(emptyOptions);
        // Some versions of Compiler also call getOptionList(); make it return the same.
        Mockito.when(mockNode.getOptionList()).thenReturn(emptyOptions);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        Converter<?> converter = compiler.createConverter(mockNode);

        // --------------------------------------------------------------------
        // 4. Verify the result.
        // --------------------------------------------------------------------
        assertNotNull("Converter should not be null", converter);
        assertTrue("Converter should be an instance of TestConverter",
                converter instanceof TestConverter);

        // The converter should have received the (empty) option list.
        TestConverter testConverter = (TestConverter) converter;
        assertEquals("Options list should be empty", emptyOptions, testConverter.getOptionList());
    }

    // ------------------------------------------------------------------------
    // Helper converter used only for this test.
    // ------------------------------------------------------------------------
    public static class TestConverter extends DynamicConverter<Object> {
        private List<String> optionList = new ArrayList<>();

        @Override
        public void start() {
            // No-op for the test.
        }

        @Override
        public String convert(Object event) {
            return "test";
        }

        @Override
        public void setOptionList(List<String> optionList) {
            // Store the options so the test can verify them.
            this.optionList = optionList;
        }

        public List<String> getOptionList() {
            return optionList;
        }
    }
}
