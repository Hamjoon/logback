package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBDTest {

    @Test
    public void testGetTitle() {
        // Arrange: create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Act & Assert: default title should be the constant defined in HTMLLayoutBase
        // (the exact default is not part of the contract we are testing, but we verify it is not null)
        assertNotNull("Default title should not be null", layout.getTitle());

        // Change the title and verify the getter returns the new value
        String newTitle = "My Custom Log Title";
        layout.setTitle(newTitle);
        assertEquals("The title returned by getTitle() should match the value set via setTitle()", 
                     newTitle, layout.getTitle());

        // Setting the title to null should be reflected by the getter (HTMLLayoutBase allows null)
        layout.setTitle(null);
        assertNull("When title is set to null, getTitle() should return null", layout.getTitle());
    }
}
