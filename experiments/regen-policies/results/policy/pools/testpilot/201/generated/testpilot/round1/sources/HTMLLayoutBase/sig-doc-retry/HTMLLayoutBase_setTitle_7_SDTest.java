package ch.qos.logback.core.html;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.Converter;

public class HTMLLayoutBase_setTitle_7_SDTest {

    @Test
    public void testSetTitle() {
        // Create a minimal concrete instance of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test.
                return "";
            }

            @Override
            public Map<String, Supplier<Converter>> getDefaultConverterSupplierMap() {
                // For the purpose of this test an empty map is sufficient.
                return Collections.emptyMap();
            }
        };

        // Verify the default title defined by HTMLLayoutBase.
        assertEquals("Logback Log Messages", layout.getTitle());

        // Change the title using the setter under test.
        String customTitle = "My Custom HTML Report";
        layout.setTitle(customTitle);

        // Verify that the title was updated correctly.
        assertEquals(customTitle, layout.getTitle());
    }
}
