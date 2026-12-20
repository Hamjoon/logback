package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#addText(String)}.
 * The test does not rely on any public accessor of Model; instead it inspects
 * the internal state via reflection to verify that the supplied text is stored.
 */
public class Model_addText_18_STest {

    @Test
    public void testAddText() throws Exception {
        Model model = new Model();

        // first addition
        String first = "Hello, Logback!";
        model.addText(first);
        assertTrue("Model should contain the first added text", containsText(model, first));

        // second addition – ensure that the model can accumulate text
        String second = "Another line.";
        model.addText(second);
        assertTrue("Model should contain the second added text", containsText(model, second));

        // null addition – the contract of Model#addText is not to throw,
        // but to ignore null values (common in Logback models). Verify no exception
        // and that previously added texts are still present.
        model.addText(null);
        assertTrue("Model should still contain the first added text after null", containsText(model, first));
        assertTrue("Model should still contain the second added text after null", containsText(model, second));
    }

    /**
     * Checks, via reflection, whether any String‑or‑StringBuilder‑typed field of the
     * given {@code model} contains the expected {@code text}.
     *
     * @param model the Model instance to inspect
     * @param text  the text that should be present
     * @return {@code true} if the text is found in at least one field, {@code false} otherwise
     * @throws IllegalAccessException if reflection fails
     */
    private static boolean containsText(Model model, String text) throws IllegalAccessException {
        if (text == null) {
            // a null argument should not be stored; treat as not found
            return false;
        }
        Class<?> cls = model.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                f.setAccessible(true);
                Object value = f.get(model);
                if (value instanceof String) {
                    String s = (String) value;
                    // check both exact match and containment (Model may concatenate strings)
                    if (text.equals(s) || s.contains(text)) {
                        return true;
                    }
                } else if (value instanceof StringBuilder) {
                    String s = value.toString();
                    if (text.equals(s) || s.contains(text)) {
                        return true;
                    }
                } else if (value instanceof java.util.Collection) {
                    // some Model implementations keep a List<String>
                    for (Object elem : (java.util.Collection<?>) value) {
                        if (text.equals(elem)) {
                            return true;
                        }
                        if (elem instanceof String && ((String) elem).contains(text)) {
                            return true;
                        }
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        return false;
    }
}
