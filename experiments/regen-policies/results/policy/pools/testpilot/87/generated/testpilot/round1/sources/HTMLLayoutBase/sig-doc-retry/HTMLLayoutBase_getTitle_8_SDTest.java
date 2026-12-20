package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SDTest {

    /**
     * Verifies that {@link HTMLLayoutBase#getTitle()} returns the default title
     * and that the title can be changed via {@link HTMLLayoutBase#setTitle(String)}.
     */
    @Test
    public void testGetTitle() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No converters are needed for this test.
                return Collections.emptyMap();
            }
        };

        // The default title defined in HTMLLayoutBase is "Logback".
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify the getter reflects the new value.
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
