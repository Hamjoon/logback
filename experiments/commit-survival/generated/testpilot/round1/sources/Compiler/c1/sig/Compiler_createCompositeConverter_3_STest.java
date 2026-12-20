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
     * A minimal CompositeConverter implementation used only for the purpose of this test.
     */
    public static class TestCompositeConverter extends CompositeConverter<Object> {
        // No additional behaviour required.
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
        //    ContextAwareBase (used for status handling) and the rule registry.
        // --------------------------------------------------------------------
        ContextAwareBase dummyContext = new ContextAwareBase() {
        };
        Compiler compiler = new Compiler(dummyContext, ruleRegistry);

        // --------------------------------------------------------------------
        // 3. Build a CompositeNode that mimics a parsed pattern fragment:
        //    %test{opt1}msg
        // --------------------------------------------------------------------
        CompositeNode compositeNode = new CompositeNode();
        compositeNode.setName("test");
        compositeNode.addOption("opt1");

        // child literal node representing the text "msg"
        LiteralNode literalChild = new LiteralNode();
        literalChild.setLiteral("msg");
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
