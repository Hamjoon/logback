package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_SDTest {

    /**
     * Verify the default title, that {@code setTitle(String)} updates the title,
     * and that a {@code null} argument is accepted (the title becomes {@code null}).
     */
    @Test
    public void testSetTitle() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The concrete HTMLLayout implementations provide a map of
                // conversion words to converter classes. For this test an empty
                // map is sufficient.
                return new HashMap<>();
            }
        };

        // 1. Default title should be the constant defined by Logback.
        assertEquals("Default title should match Logback's default",
                "Logback Log Messages", layout.getTitle());

        // 2. Setting a non‑null title updates the internal state.
        String newTitle = "My Custom HTML Report";
        layout.setTitle(newTitle);
        assertEquals("Title should be updated to the supplied value", newTitle, layout.getTitle());

        // 3. Setting a null title should result in a null title (no NPE should be thrown).
        layout.setTitle(null);
        assertNull("Title should become null after setting null", layout.getTitle());
    }
}
