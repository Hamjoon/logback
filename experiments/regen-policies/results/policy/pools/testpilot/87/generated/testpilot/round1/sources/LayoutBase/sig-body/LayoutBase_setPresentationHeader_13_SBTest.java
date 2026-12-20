package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutBase#setPresentationHeader(String)}.
 */
public class LayoutBase_setPresentationHeader_13_SBTest {

    @Test
    public void testSetPresentationHeader() throws Exception {
        // Arrange: create a concrete instance of LayoutBase (it is abstract)
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        };

        // Act: set a non‑null header
        String header = "My Presentation Header";
        layout.setPresentationHeader(header);

        // Assert: the protected field 'presentationHeader' must contain the value we set
        Field field = LayoutBase.class.getDeclaredField("presentationHeader");
        field.setAccessible(true);
        Object actual = field.get(layout);
        assertEquals("The presentationHeader field should be set to the supplied value", header, actual);

        // Act: set a null header
        layout.setPresentationHeader(null);

        // Assert: the field should now be null
        actual = field.get(layout);
        assertNull("The presentationHeader field should be null after setting null", actual);
    }
}
