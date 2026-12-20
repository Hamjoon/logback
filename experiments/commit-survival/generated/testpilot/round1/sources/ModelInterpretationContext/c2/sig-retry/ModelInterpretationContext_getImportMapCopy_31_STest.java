package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#getImportMapCopy()}.
 */
public class ModelInterpretationContext_getImportMapCopy_31_STest {

    @Test
    public void testGetImportMapCopy() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a fresh ModelInterpretationContext with a concrete Context.
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();                     // concrete Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // -----------------------------------------------------------------
        // 2. Populate the internal import map via reflection (the class does not
        //    expose a public mutator for the map in the current Logback version).
        // -----------------------------------------------------------------
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) importMapField.get(mic);
        internalMap.put("aliasA", "com.example.ClassA");
        internalMap.put("aliasB", "com.example.ClassB");

        // -----------------------------------------------------------------
        // 3. Verify that the copy reflects the current state of the internal map.
        // -----------------------------------------------------------------
        Map<String, String> copy1 = mic.getImportMapCopy();
        assertEquals("Copy should contain exactly two entries", 2, copy1.size());
        assertEquals("com.example.ClassA", copy1.get("aliasA"));
        assertEquals("com.example.ClassB", copy1.get("aliasB"));

        // -----------------------------------------------------------------
        // 4. Modify the returned copy and ensure the internal map is NOT affected.
        // -----------------------------------------------------------------
        copy1.put("aliasC", "com.example.ClassC"); // mutate the copy

        // The internal map should still have only the original two entries.
        Map<String, String> copy2 = mic.getImportMapCopy();
        assertEquals("Internal map must remain unchanged after mutating the copy", 2, copy2.size());
        assertFalse("aliasC must not be present in the internal map", copy2.containsKey("aliasC"));
        assertTrue("aliasA must still be present", copy2.containsKey("aliasA"));
        assertTrue("aliasB must still be present", copy2.containsKey("aliasB"));
    }
}
