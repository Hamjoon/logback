package ch.qos.logback.core.html;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getCssBuilder_3_SBTest {

    @Test
    public void testGetCssBuilder() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the concrete implementation is not needed for this test.
                return new HashMap<>();
            }
        };

        // First call – should return a non‑null CssBuilder instance.
        HTMLLayoutBase.CssBuilder firstBuilder = layout.getCssBuilder();
        assertNotNull("CssBuilder should not be null on first call", firstBuilder);

        // Second call – should return the same instance (not a new one).
        HTMLLayoutBase.CssBuilder secondBuilder = layout.getCssBuilder();
        assertSame("CssBuilder should be the same instance on subsequent calls", firstBuilder, secondBuilder);

        // Mutate the builder and verify the mutation is visible through the getter.
        String testRule = "body { background:#f0f0f0; }";
        firstBuilder.append(testRule);
        assertTrue("Mutated CssBuilder should contain the appended rule",
                layout.getCssBuilder().toString().contains(testRule));
    }
}
