package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBTest {

    @Test
    public void testGetTitle() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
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
        };

        // Verify that the title can be set and retrieved correctly
        String expectedTitle = "Custom HTML Report";
        layout.setTitle(expectedTitle);
        assertEquals("The title returned by getTitle() should match the value set via setTitle()", 
                     expectedTitle, layout.getTitle());
    }
}
