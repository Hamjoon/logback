package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests the {@link Compiler#compile()} method.
 */
public class Compiler_compile_1_SBTest {

    /**
     * A very small dummy converter that pretends to handle the %msg conversion word.
     * It simply extends {@link Converter} and does not perform any real conversion – the
     * test only needs the class to exist so that the compiler can instantiate it.
     */
    public static class DummyMessageConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            // No real conversion needed for the test.
            return null;
        }
    }

    @Test
    public void testCompile() {
        // ------------------------------------------------------------
        // Build a pattern that contains a known simple keyword (%msg) and
        // an unknown keyword (%unknown). The unknown keyword should be
        // replaced by a LiteralConverter containing a parser‑error marker
        // and an ErrorStatus should be added to the context.
        // ------------------------------------------------------------
        String pattern = "%msg %unknown";

        // Parse the pattern into a node tree.
        Parser<Object> parser = new Parser<>(pattern);
        Compiler<Object>.Node top = parser.parse();

        // Provide a minimal converter map that knows how to handle %msg.
        Map<String, Class<? extends Converter<Object>>> converterMap = new HashMap<>();
        converterMap.put("msg", DummyMessageConverter.class); // %msg is a valid conversion word

        // Create the compiler, set a context to capture statuses and compile.
        ContextBase context = new ContextBase();
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();

        // ------------------------------------------------------------
        // Verify the linked list of converters produced by compile().
        // Expected order:
        //   1. DummyMessageConverter (for %msg)
        //   2. LiteralConverter containing a single space (the literal between the two keywords)
        //   3. LiteralConverter containing the parser‑error marker for %unknown
        // ------------------------------------------------------------
        assertNotNull("Head converter must not be null", head);
        assertTrue("First converter should be a DummyMessageConverter",
                head instanceof DummyMessageConverter);

        Converter<Object> second = head.getNext();
        assertNotNull("Second converter must not be null", second);
        assertTrue("Second converter should be a LiteralConverter", second instanceof LiteralConverter);
        assertEquals("Second converter literal value", " ",
                ((LiteralConverter) second).getLiteral());

        Converter<Object> third = second.getNext();
        assertNotNull("Third converter must not be null", third);
        assertTrue("Third converter should be a LiteralConverter", third instanceof LiteralConverter);
        assertEquals("Third converter literal value",
                "%PARSER_ERROR[unknown]",
                ((LiteralConverter) third).getLiteral());

        // ------------------------------------------------------------
        // Verify that an ErrorStatus was added to the context for the unknown keyword.
        // ------------------------------------------------------------
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus for the unknown conversion word must be present",
                statusList,
                Matchers.hasItem(Matchers.<Status>hasProperty("message",
                        Matchers.containsString("[unknown] is not a valid conversion word"))));
    }
}
