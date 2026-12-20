package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileFooter_9_SBTest {

    @Test
    public void testGetFileFooter() {
        // 1. Verify the default value is null when the footer has not been set.
        LayoutBase<Object> defaultLayout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };
        assertNull("File footer should be null by default", defaultLayout.getFileFooter());

        // 2. Verify that a concrete subclass can set the protected field and the getter returns it.
        LayoutBase<Object> customLayout = new LayoutBase<Object>() {
            {
                // Directly assign to the protected field defined in LayoutBase
                this.fileFooter = "MyCustomFooter";
            }

            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };
        assertEquals("MyCustomFooter", customLayout.getFileFooter());
    }
}
