package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests the {@link Compiler#createConverter(Compiler.SimpleKeywordNode)} method.
 */
public class Compiler_createConverter_2_SDTest {

    /**
     * Verifies that a known keyword results in an instantiated converter and that
     * any options supplied in the {@link Compiler.SimpleKeywordNode} are correctly
     * propagated to the created {@link DynamicConverter}.
     */
    @Test
    public void testCreateConverter() {
        // --------------------------------------------------------------------
        // 1. Prepare a Compiler instance and register a test converter class.
        // --------------------------------------------------------------------
        Compiler compiler = new Compiler();

        // a tiny DynamicConverter implementation that exposes its option list
        class TestConverter extends DynamicConverter<Object> {
            private static final long serialVersionUID = 1L;

            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }

            /** expose the protected option list for verification */
            List<String> getOptionList() {
                return this.optionList;
            }
        }

        // register the converter under the keyword "test"
        compiler.converterMap.put("test", TestConverter.class);

        // --------------------------------------------------------------------
        // 2. Build a SimpleKeywordNode that uses the registered keyword and
        //    supplies a single option.
        // --------------------------------------------------------------------
        List<String> options = Collections.singletonList("myOption");
        Compiler.SimpleKeywordNode node = compiler.new SimpleKeywordNode("test", options);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        Converter<?> result = compiler.createConverter(node);

        // --------------------------------------------------------------------
        // 4. Verify the outcome.
        // --------------------------------------------------------------------
        assertNotNull("Converter should not be null for a known keyword", result);
        assertTrue("Returned converter must be an instance of TestConverter",
                result instanceof TestConverter);

        TestConverter testConverter = (TestConverter) result;
        List<String> storedOptions = testConverter.getOptionList();

        assertNotNull("Option list should be initialised when options are supplied", storedOptions);
        assertEquals("Exactly one option should have been stored", 1, storedOptions.size());
        assertEquals("Stored option must match the supplied value", "myOption", storedOptions.get(0));
    }
}
