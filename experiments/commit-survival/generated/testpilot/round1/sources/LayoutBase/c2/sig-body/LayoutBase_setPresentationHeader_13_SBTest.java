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
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        };

        // Define a header string and set it
        String expectedHeader = "My Presentation Header";
        layout.setPresentationHeader(expectedHeader);

        // Use reflection to access the protected field 'presentationHeader'
        Field headerField = LayoutBase.class.getDeclaredField("presentationHeader");
        headerField.setAccessible(true);
        Object actualHeader = headerField.get(layout);

        // Verify that the header was stored correctly
        assertEquals("The presentation header should be stored unchanged",
                     expectedHeader, actualHeader);
    }
}
