package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getTitle()}.
 */
public class HTMLLayoutBase_getTitle_8_SBTest {

    @Test
    public void testGetTitle() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (setTitle / getTitle) behave as in the original implementation.
        HTMLLayoutBase<?> layout = Mockito.mock(HTMLLayoutBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify that the default title is not null (the implementation defines a default).
        assertNotNull("Default title should not be null", layout.getTitle());

        // Change the title and verify that the getter returns the new value.
        String newTitle = "My Custom HTML Log Title";
        layout.setTitle(newTitle);
        assertEquals("Getter should return the title set via setter", newTitle, layout.getTitle());
    }
}
