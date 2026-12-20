package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBDTest {

    @Test
    public void testGetTitle() {
        // Create a minimal concrete instance of HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test
                return "";
            }

            @Override
            public Map<String, Class<? extends Converter>> getDefaultConverterMap() {
                // Provide a minimal (empty) converter map required by the abstract class
                return new HashMap<>();
            }
        };

        // Verify the default title supplied by HTMLLayoutBase
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify that getTitle reflects the new value
        String newTitle = "My Test Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
