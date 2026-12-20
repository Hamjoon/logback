package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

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
