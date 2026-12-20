package ch.qos.logback.core.html;

import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SDTest {

    /**
     * Simple concrete subclass of {@link HTMLLayoutBase} that provides
     * no‑op implementations for the abstract methods. This allows us to
     * instantiate the otherwise abstract class and exercise {@code getTitle()}
     * and {@code setTitle(String)}.
     */
    private static class DummyHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected String getHeaderFragment() {
            return "";
        }

        @Override
        protected String getFooterFragment() {
            return "";
        }

        @Override
        protected String getBodyFragment(Object event) {
            return "";
        }

        /**
         * {@link HTMLLayoutBase} also declares {@code getDefaultConverterMap()}
         * as an abstract method. For the purpose of this test we can simply
         * return an empty map.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetTitle() {
        // Create a concrete instance of the abstract HTMLLayoutBase
        DummyHTMLLayout layout = new DummyHTMLLayout();

        // 1. Verify the default title defined by HTMLLayoutBase
        assertEquals("Logback", layout.getTitle());

        // 2. Change the title and verify that the getter reflects the new value
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
