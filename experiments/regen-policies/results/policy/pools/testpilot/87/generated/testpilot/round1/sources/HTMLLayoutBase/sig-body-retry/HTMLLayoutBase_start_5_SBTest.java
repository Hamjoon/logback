package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBTest {

    @Test
    public void testStart() {
        // Mock a Context – the layout only needs a non‑null context for the parser.
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<String> layout = new HTMLLayoutBase<String>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            // HTMLLayoutBase also declares this abstract method.
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return Collections.emptyMap();
            }
        };

        // Configure the layout with a valid pattern and the mocked context.
        layout.setContext(mockContext);
        layout.setPattern("%msg");   // a simple, syntactically correct pattern

        // Invoke the method under test.
        layout.start();

        // Verify that the layout has been marked as started.
        assertTrue("Layout should be started when the pattern is valid", layout.isStarted());

        // The compiled head should not be null (indicates the parser succeeded).
        // Use reflection because 'head' is a protected field in HTMLLayoutBase.
        try {
            java.lang.reflect.Field headField = HTMLLayoutBase.class.getDeclaredField("head");
            headField.setAccessible(true);
            Object head = headField.get(layout);
            assertNotNull("Compiled head should not be null after successful start", head);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking the compiled head: " + e.getMessage());
        }
    }
}
