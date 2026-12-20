package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setPostCompileProcessor_3_SBTest {

    @Test
    public void testSetPostCompileProcessor() throws Exception {
        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No default converters needed for this test
                return Collections.emptyMap();
            }

            @Override
            public Map<String, String> getEffectiveConverterMap() {
                // No converters needed for this test
                return Collections.emptyMap();
            }
        };

        // Dummy PostCompileProcessor that does nothing
        PostCompileProcessor<String> dummyProcessor = new PostCompileProcessor<String>() {
            @Override
            public void process(Context context, Converter<String> head) {
                // no‑op
            }
        };

        // Set the processor and verify via reflection that the field was updated
        layout.setPostCompileProcessor(dummyProcessor);
        Field f = PatternLayoutBase.class.getDeclaredField("postCompileProcessor");
        f.setAccessible(true);
        Object stored = f.get(layout);
        assertSame("The stored processor should be the one we set", dummyProcessor, stored);

        // Setting a null processor should clear the field
        layout.setPostCompileProcessor(null);
        Object cleared = f.get(layout);
        assertNull("The stored processor should be null after clearing", cleared);
    }
}
