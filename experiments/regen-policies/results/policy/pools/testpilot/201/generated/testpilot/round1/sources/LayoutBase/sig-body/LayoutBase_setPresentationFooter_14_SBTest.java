package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class LayoutBase_setPresentationFooter_14_SBTest {

    @Test
    public void testSetPresentationFooter() throws Exception {
        // Create a concrete instance of LayoutBase (it's abstract) via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Verify default value is null
        Field footerField = LayoutBase.class.getDeclaredField("presentationFooter");
        footerField.setAccessible(true);
        assertNull("presentationFooter should be null before setting", footerField.get(layout));

        // Set a non‑null footer and verify the field is updated
        String expectedFooter = "Test Footer";
        layout.setPresentationFooter(expectedFooter);
        assertEquals("presentationFooter should be set to the provided string", expectedFooter,
                footerField.get(layout));

        // Set footer to null and verify the field becomes null again
        layout.setPresentationFooter(null);
        assertNull("presentationFooter should be null after setting null", footerField.get(layout));
    }
}
