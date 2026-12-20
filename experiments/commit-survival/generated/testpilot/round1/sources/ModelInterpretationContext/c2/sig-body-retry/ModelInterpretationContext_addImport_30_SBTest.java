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
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#addImport(String, String)}.
 */
public class ModelInterpretationContext_addImport_30_SBTest {

    @Test
    public void testAddImport() throws Exception {
        // Create a fresh instance of ModelInterpretationContext.
        // The constructor requires a Context; we use ContextBase (a concrete implementation).
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // First import
        mic.addImport("stemA", "com.example.Foo");
        // Second import with a different stem
        mic.addImport("stemB", "org.sample.Bar");
        // Overwrite the first stem with a new fully‑qualified class name
        mic.addImport("stemA", "com.example.NewFoo");

        // Use reflection to obtain the private importMap field.
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Verify that the map contains the expected entries.
        assertEquals("Map should contain exactly two entries", 2, importMap.size());
        assertEquals("com.example.NewFoo", importMap.get("stemA"));
        assertEquals("org.sample.Bar", importMap.get("stemB"));
    }
}
