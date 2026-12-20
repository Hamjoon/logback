package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBDTest {

    @Test
    public void testSetPattern() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of HTMLLayoutBase (the class is abstract)
        // -----------------------------------------------------------------
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }
        };

        // -----------------------------------------------------------------
        // 2. Provide a Context (required for start()) and set a simple pattern
        // -----------------------------------------------------------------
        layout.setContext(new ContextBase());
        String pattern = "%msg";
        layout.setPattern(pattern);

        // -----------------------------------------------------------------
        // 3. Verify that the private field 'pattern' really holds the value we set
        // -----------------------------------------------------------------
        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("Pattern field should contain the value passed to setPattern",
                pattern, patternField.get(layout));

        // -----------------------------------------------------------------
        // 4. Start the layout – this will compile the pattern internally
        // -----------------------------------------------------------------
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // -----------------------------------------------------------------
        // 5. No need to create a logging event – the purpose of this test is to
        //    ensure that setPattern correctly stores the value and that the
        //    layout can be started without throwing exceptions.
        // -----------------------------------------------------------------
    }
}
