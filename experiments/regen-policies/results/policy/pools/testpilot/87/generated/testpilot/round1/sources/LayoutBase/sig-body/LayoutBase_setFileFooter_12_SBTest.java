package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class LayoutBase_setFileFooter_12_SBTest {

    @Test
    public void testSetFileFooter() throws Exception {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Set a non‑null footer and verify the protected field is updated
        layout.setFileFooter("MY_FOOTER");
        Field footerField = LayoutBase.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        assertEquals("MY_FOOTER", footerField.get(layout));

        // Set a null footer and verify the field becomes null
        layout.setFileFooter(null);
        assertNull(footerField.get(layout));
    }
}
