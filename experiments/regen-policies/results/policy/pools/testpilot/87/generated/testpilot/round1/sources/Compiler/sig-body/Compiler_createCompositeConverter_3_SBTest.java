package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.List;
import ch.qos.logback.core.status.Status;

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
        Compiler compiler = new Compiler();               // Compiler extends ContextAwareBase
        compiler.setContext(context);                     // initialise the context

        // --------------------------------------------------------------------
        // Prepare a converter map with a single known keyword
        // --------------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("my", MyCompositeConverter.class.getName());

        // inject the map via reflection (the field is package‑private in the real class)
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // --------------------------------------------------------------------
        // Helper to create a CompositeNode with a given value (keyword)
        // --------------------------------------------------------------------
        CompositeNode node = new CompositeNode();
        Field valueField = CompositeNode.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // ------------------- 1) Known keyword ------------------------------
        valueField.set(node, "my");
        CompositeConverter<Object> cc = compiler.createCompositeConverter(node);
        assertNotNull("CompositeConverter should be created for known keyword", cc);
        assertTrue("Returned instance must be of type MyCompositeConverter",
                cc instanceof MyCompositeConverter);

        // ------------------- 2) Unknown keyword ----------------------------
        valueField.set(node, "unknown");
        CompositeConverter<Object> ccUnknown = compiler.createCompositeConverter(node);
        assertNull("CompositeConverter should be null for unknown keyword", ccUnknown);

        // Verify that an ErrorStatus was added to the context
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean found = false;
        for (Status s : statuses) {
            if (s instanceof ErrorStatus && s.getMessage().contains("There is no conversion class registered for composite conversion word [unknown]")) {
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
