package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SDTest {

    @Test
    public void testGetTitle() {
        // Create a concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, Supplier<Converter>> getDefaultConverterSupplierMap() {
                // For the purpose of this test an empty map is sufficient
                return new HashMap<>();
            }
        };

        // Verify the default title (as defined in HTMLLayoutBase)
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify the getter reflects the new value
        String customTitle = "My Custom Title";
        layout.setTitle(customTitle);
        assertEquals(customTitle, layout.getTitle());
    }
}
