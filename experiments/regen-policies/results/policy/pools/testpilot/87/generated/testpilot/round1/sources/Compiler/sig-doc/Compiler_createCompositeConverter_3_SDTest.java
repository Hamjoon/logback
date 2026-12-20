package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_SDTest {

    /**
     * Verify that {@link Compiler#createCompositeConverter(CompositeNode)} correctly
     * instantiates a {@link CompositeConverter} that is registered in the
     * {@code compositeConverterMap}, sets the options on the created instance and
     * returns it.
     */
    @Test
    public void testCreateCompositeConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1) Prepare a dummy CompositeConverter implementation.
        // --------------------------------------------------------------------
        class MyCompositeConverter extends CompositeConverter<Object> {
            // No additional behaviour required for this test.
        }

        // --------------------------------------------------------------------
        // 2) Build a CompositeNode with a name that matches the entry in the map
        //    and a single option.
        // --------------------------------------------------------------------
        CompositeNode node = new CompositeNode();

        // The fields of CompositeNode are package‑private; we set them via reflection.
        Field nameField = CompositeNode.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(node, "myComposite");

        Field optionsField = CompositeNode.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(node, Collections.singletonList("optValue"));

        // --------------------------------------------------------------------
        // 3) Create a Compiler instance and inject a compositeConverterMap that
        //    maps the node name to our dummy converter class.
        // --------------------------------------------------------------------
        ContextAwareBase context = new ContextAwareBase() {
        };
        Compiler compiler = new Compiler(context);

        Field mapField = Compiler.class.getDeclaredField("compositeConverterMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> compositeMap = (Map<String, String>) mapField.get(compiler);
        if (compositeMap == null) {
            compositeMap = new HashMap<>();
            mapField.set(compiler, compositeMap);
        }
        compositeMap.put("myComposite", MyCompositeConverter.class.getName());

        // --------------------------------------------------------------------
        // 4) Invoke the method under test.
        // --------------------------------------------------------------------
        CompositeConverter<?> converter = compiler.createCompositeConverter(node);

        // --------------------------------------------------------------------
        // 5) Assertions.
        // --------------------------------------------------------------------
        assertNotNull("The converter should not be null", converter);
        assertTrue("The converter should be an instance of MyCompositeConverter",
                converter instanceof MyCompositeConverter);
        // The option we set on the node must be transferred to the converter.
        assertEquals("optValue", converter.getFirstOption());
    }
}
