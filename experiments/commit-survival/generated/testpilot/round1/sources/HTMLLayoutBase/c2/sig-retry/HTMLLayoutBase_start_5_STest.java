package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_STest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of the (normally generic) HTMLLayoutBase.
        // The abstract method getDefaultConverterMap() is implemented with an empty map,
        // which is sufficient for this test because we are only interested in the
        // default‑pattern handling performed by start().
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        };

        // Give it a context – required for start()
        layout.setContext(new ContextBase());

        // Ensure the pattern is null so the default will be applied inside start()
        layout.setPattern(null);

        // Invoke the method under test
        layout.start();

        // 1. The layout must be marked as started
        assertTrue("Layout should be started after start()", layout.isStarted());

        // 2. The pattern field should have been replaced by the default pattern
        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String actualPattern = (String) patternField.get(layout);

        Field defaultPatternField = HTMLLayoutBase.class.getDeclaredField("DEFAULT_PATTERN");
        defaultPatternField.setAccessible(true);
        String expectedDefaultPattern = (String) defaultPatternField.get(null);

        assertEquals("Pattern should be set to the default when null",
                expectedDefaultPattern, actualPattern);

        // 3. The compiled head converter must be non‑null (i.e., the pattern was parsed successfully)
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull("Compiled head converter should not be null after start()", head);
    }
}
