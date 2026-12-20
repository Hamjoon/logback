package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.parser.Compiler;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_SBTest {

    /**
     * Tests that {@link Compiler#createCompositeConverter(CompositeNode)} correctly
     * instantiates a registered composite converter and returns {@code null} with an
     * appropriate error status when the keyword is not registered.
     */
    @Test
    public void testCreateCompositeConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a dummy composite converter class.
        // --------------------------------------------------------------------
        class DummyCompositeConverter extends CompositeConverter<Object> {
            @Override
            protected String transform(Object event, String in) {
                return in; // trivial implementation
            }
        }

        // --------------------------------------------------------------------
        // 2. Create a Compiler instance and inject a converter map and a context.
        // --------------------------------------------------------------------
        Compiler<Object> compiler = new Compiler<Object>() {
            // no additional behaviour – we just need a concrete instance
        };

        // set a simple Context (required by OptionHelper.instantiateByClassName)
        Context context = new ContextBase();
        // use reflection because the fields are protected in the real class
        Field contextField = Compiler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(compiler, context);

        // populate the converter map with our dummy converter
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("dummy", DummyCompositeConverter.class.getName());

        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // --------------------------------------------------------------------
        // 3. Positive case – keyword is registered.
        // --------------------------------------------------------------------
        CompositeNode knownNode = Mockito.mock(CompositeNode.class);
        Mockito.when(knownNode.getValue()).thenReturn("dummy");

        CompositeConverter<Object> created = compiler.createCompositeConverter(knownNode);
        assertNotNull("CompositeConverter should be created for a known keyword", created);
        assertTrue("Created converter must be an instance of DummyCompositeConverter",
                created instanceof DummyCompositeConverter);

        // --------------------------------------------------------------------
        // 4. Negative case – keyword is NOT registered.
        // --------------------------------------------------------------------
        CompositeNode unknownNode = Mockito.mock(CompositeNode.class);
        Mockito.when(unknownNode.getValue()).thenReturn("unknown");

        // clear any previous statuses to isolate this check
        StatusManager sm = compiler.getStatusManager();
        sm.clear();

        CompositeConverter<Object> notCreated = compiler.createCompositeConverter(unknownNode);
        assertNull("CompositeConverter should be null for an unknown keyword", notCreated);

        // Verify that an ErrorStatus with the expected message was added.
        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());
        Status status = statuses.get(0);
        assertTrue("The status should be an ErrorStatus", status instanceof ErrorStatus);
        assertTrue("Error message should mention the unknown keyword",
                status.getMessage().contains("There is no conversion class registered for composite conversion word [unknown]"));
    }
}
