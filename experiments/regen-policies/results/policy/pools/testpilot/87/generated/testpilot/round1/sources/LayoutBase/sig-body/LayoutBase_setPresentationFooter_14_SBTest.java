package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutBase#setPresentationFooter(String)}.
 */
public class LayoutBase_setPresentationFooter_14_SBTest {

    @Test
    public void testSetPresentationFooter() throws Exception {
        // Create a concrete instance of LayoutBase (it is abstract)
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        };

        // Verify default value is null
        Field footerField = LayoutBase.class.getDeclaredField("presentationFooter");
        footerField.setAccessible(true);
        assertNull("Initial presentationFooter should be null", footerField.get(layout));

        // Set a non‑null footer and verify
        String footer = "Test Footer";
        layout.setPresentationFooter(footer);
        assertEquals("presentationFooter should be set to the provided string", footer,
                footerField.get(layout));

        // Set null and verify the field is cleared
        layout.setPresentationFooter(null);
        assertNull("presentationFooter should be null after setting null", footerField.get(layout));
    }
}
