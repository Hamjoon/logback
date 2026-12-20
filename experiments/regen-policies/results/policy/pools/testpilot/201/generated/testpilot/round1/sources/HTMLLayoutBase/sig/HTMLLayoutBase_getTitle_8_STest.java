package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_STest {

    @Test
    public void testGetTitle() {
        // Instance without setting a title – should return null
        HTMLLayoutBase defaultLayout = new HTMLLayoutBase() {
            @Override public String getHeader() { return null; }
            @Override public String getFooter() { return null; }
            @Override public String doLayout(Object event) { return null; }
        };
        assertNull("The default title should be null", defaultLayout.getTitle());

        // Instance with a custom title – should return the value set via setTitle()
        HTMLLayoutBase customLayout = new HTMLLayoutBase() {
            @Override public String getHeader() { return null; }
            @Override public String getFooter() { return null; }
            @Override public String doLayout(Object event) { return null; }
        };
        String expectedTitle = "My Custom Title";
        customLayout.setTitle(expectedTitle);
        assertEquals("The title returned by getTitle() should match the value set via setTitle()",
                     expectedTitle, customLayout.getTitle());
    }
}
