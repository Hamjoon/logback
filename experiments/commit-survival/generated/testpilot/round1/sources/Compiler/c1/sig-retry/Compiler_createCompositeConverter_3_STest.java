package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_STest {

    /**
     * A minimal {@link CompositeConverter} implementation used only for the purpose
     * of this test. The {@code transform} method is not exercised by the test, so
     * it simply returns the input string unchanged.
     */
    public static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for the test – just return the input.
            return in;
        }
    }

    @Test
    public void testCreateCompositeConverter() {
        // --------------------------------------------------------------------
        // 1. Prepare a rule registry that maps the name "test" to the test
        //    CompositeConverter implementation.
        // --------------------------------------------------------------------
        Map<String, String> ruleRegistry = new HashMap<>();
        ruleRegistry.put("test", TestCompositeConverter.class.getName());

        // --------------------------------------------------------------------
        // 2. Create a Compiler instance.  The Compiler constructor expects a
        //    Node (used as a dummy context) and the rule registry.
        // --------------------------------------------------------------------
        // The concrete Node implementation is irrelevant for this test; we
        // simply supply a root CompositeNode.
        Compiler compiler = new Compiler(new CompositeNode("root"), ruleRegistry);

        // --------------------------------------------------------------------
        // 3. Build a CompositeNode that mimics a parsed pattern fragment:
        //    %test{opt1}msg
        // --------------------------------------------------------------------
        CompositeNode compositeNode = new CompositeNode("test");
        compositeNode.addOption("opt1");

        // child literal node representing the text "msg"
        LiteralNode literalChild = new LiteralNode("msg");
        compositeNode.addChild(literalChild);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        CompositeConverter<?> result = compiler.createCompositeConverter(compositeNode);

        // --------------------------------------------------------------------
        // 5. Verify that the returned converter is of the expected type,
        //    that the option list was transferred correctly and that the
        //    child converter hierarchy was built as expected.
        // --------------------------------------------------------------------
        assertNotNull("CompositeConverter should not be null", result);
        assertTrue("Result should be an instance of TestCompositeConverter",
                result instanceof TestCompositeConverter);

        // The first (and only) option should be "opt1".
        assertEquals("opt1", result.getFirstOption());

        // The child converter should be a LiteralConverter with literal "msg".
        Converter<?> child = result.getChildConverter();
        assertNotNull("Child converter should not be null", child);
        assertTrue("Child converter should be a LiteralConverter",
                child instanceof LiteralConverter);
        assertEquals("msg", ((LiteralConverter) child).getLiteral());
    }
}
