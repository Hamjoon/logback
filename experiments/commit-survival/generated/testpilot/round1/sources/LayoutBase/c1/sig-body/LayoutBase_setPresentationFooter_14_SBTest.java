package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutBase#setPresentationFooter(String)}.
 */
public class LayoutBase_setPresentationFooter_14_SBTest {

    @Test
    public void testSetPresentationFooter() throws Exception {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        };

        // Define a footer string and set it
        String expectedFooter = "My Footer © 2026";
        layout.setPresentationFooter(expectedFooter);

        // Use reflection to access the protected field 'presentationFooter'
        Field footerField = LayoutBase.class.getDeclaredField("presentationFooter");
        footerField.setAccessible(true);
        Object actualFooter = footerField.get(layout);

        // Verify that the field was correctly updated
        assertEquals("The presentationFooter field should contain the value passed to setPresentationFooter",
                     expectedFooter, actualFooter);
    }
}
