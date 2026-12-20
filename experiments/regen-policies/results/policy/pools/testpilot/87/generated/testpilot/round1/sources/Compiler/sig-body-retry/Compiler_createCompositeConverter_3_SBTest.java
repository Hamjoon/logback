package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link Compiler#createCompositeConverter(ch.qos.logback.core.pattern.parser.CompositeNode)}.
 */
public class Compiler_createCompositeConverter_3_SBTest {

    /**
     * Verifies that a known keyword results in a correctly instantiated CompositeConverter
     * and that an unknown keyword produces an error status and returns {@code null}.
     */
    @Test
    public void testCreateCompositeConverter() throws Exception {
        // --------------------------------------------------------------------
        // Set up a real Context and a Compiler instance
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();

        // a dummy root node required by the Compiler constructor
        Node<?> rootNode = new Node<>("root");

        // --------------------------------------------------------------------
        // Prepare a converter map with a single known keyword
        // --------------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("my", MyCompositeConverter.class.getName());

        // create the compiler with the dummy root node and the map above
        Compiler compiler = new Compiler(rootNode, converterMap);
        compiler.setContext(context);                     // initialise the context

        // --------------------------------------------------------------------
        // 1) Known keyword – should create a CompositeConverter instance
        // --------------------------------------------------------------------
        CompositeNode knownNode = new CompositeNode("my");
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> cc = compiler.createCompositeConverter(knownNode);
        assertNotNull("CompositeConverter should be created for known keyword", cc);
        assertTrue("Returned instance must be of type MyCompositeConverter",
                cc instanceof MyCompositeConverter);

        // --------------------------------------------------------------------
        // 2) Unknown keyword – should return null and log an ErrorStatus
        // --------------------------------------------------------------------
        CompositeNode unknownNode = new CompositeNode("unknown");
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> ccUnknown = compiler.createCompositeConverter(unknownNode);
        assertNull("CompositeConverter should be null for unknown keyword", ccUnknown);

        // Verify that an ErrorStatus was added to the context
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean found = false;
        for (Status s : statuses) {
            if (s instanceof ErrorStatus &&
                s.getMessage().contains("There is no conversion class registered for composite conversion word [unknown]")) {
                found = true;
                break;
            }
        }
        assertTrue("An ErrorStatus for the unknown keyword must be present", found);
    }

    /**
     * Minimal concrete CompositeConverter used only for the test.
     */
    public static class MyCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // simple pass‑through implementation
            return in;
        }
    }
}
