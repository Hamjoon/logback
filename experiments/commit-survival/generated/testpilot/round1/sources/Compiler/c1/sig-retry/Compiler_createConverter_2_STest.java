package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link Compiler#createConverter(SimpleKeywordNode)}.
 *
 * <p>This test creates a custom {@code TestConverter} class, registers it under the
 * keyword {@code "test"} by supplying a rule map to the {@link Compiler} constructor,
 * builds a {@link SimpleKeywordNode} instance that represents the keyword {@code "test"}
 * with an empty option list, and finally verifies that {@code createConverter}
 * returns an instance of {@code TestConverter} with the expected (empty) options.</p>
 */
public class Compiler_createConverter_2_STest {

    @Test
    public void testCreateConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a rule map that registers the test keyword.
        // --------------------------------------------------------------------
        Map<String, String> ruleMap = new HashMap<>();
        ruleMap.put("test", TestConverter.class.getName());

        // --------------------------------------------------------------------
        // 2. Create a Compiler instance. The first argument (the root node) is
        //    not used by {@code createConverter}, so we can safely pass {@code null}.
        // --------------------------------------------------------------------
        Compiler compiler = new Compiler(null, ruleMap);

        // --------------------------------------------------------------------
        // 3. Build a SimpleKeywordNode representing the keyword "test" with an
        //    empty option list.  We use reflection because the constructor and
        //    fields are not public in the Logback source.
        // --------------------------------------------------------------------
        Constructor<SimpleKeywordNode> ctor = SimpleKeywordNode.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SimpleKeywordNode node = ctor.newInstance();

        // set the keyword field
        Field keywordField = SimpleKeywordNode.class.getDeclaredField("keyword");
        keywordField.setAccessible(true);
        keywordField.set(node, "test");

        // set the option list field (empty list)
        Field optionListField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        optionListField.set(node, Collections.emptyList());

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        Converter<?> converter = compiler.createConverter(node);

        // --------------------------------------------------------------------
        // 5. Verify the result.
        // --------------------------------------------------------------------
        assertNotNull("Converter should not be null", converter);
        assertTrue("Converter should be an instance of TestConverter",
                converter instanceof TestConverter);

        TestConverter testConverter = (TestConverter) converter;
        assertEquals("Options list should be empty",
                Collections.emptyList(),
                testConverter.getOptionList());
    }

    // ------------------------------------------------------------------------
    // Helper converter used only for this test.
    // ------------------------------------------------------------------------
    public static class TestConverter extends DynamicConverter<Object> {
        private List<String> optionList = Collections.emptyList();

        @Override
        public void start() {
            // No‑op for the test.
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
