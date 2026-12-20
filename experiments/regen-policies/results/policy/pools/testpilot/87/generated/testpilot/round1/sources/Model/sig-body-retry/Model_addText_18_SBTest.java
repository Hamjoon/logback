package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_addText_18_SBTest {

    @Test
    public void testAddText() throws Exception {
        Model model = new Model();

        // first call – bodyText should be set to the argument
        model.addText("Hello");
        assertEquals("Hello", getBodyText(model));

        // second call – argument should be appended
        model.addText(" World");
        assertEquals("Hello World", getBodyText(model));

        // adding a null string when bodyText is already non‑null
        // The current implementation ignores null arguments, so the value stays unchanged
        model.addText(null);
        assertEquals("Hello World", getBodyText(model));

        // reset model to test null initial bodyText handling
        Model freshModel = new Model();
        freshModel.addText(null);
        // When bodyText is null and argument is null, the field stays null
        assertNull(getBodyText(freshModel));

        // subsequent non‑null addition after a null argument should produce just the new text
        freshModel.addText("X");
        assertEquals("X", getBodyText(freshModel));
    }

    /**
     * Uses reflection to read the private {@code bodyText} field from {@link Model}.
     */
    private static String getBodyText(Model model) throws Exception {
        Field field = Model.class.getDeclaredField("bodyText");
        field.setAccessible(true);
        return (String) field.get(model);
    }
}
