package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link PatternLayoutBase#setPostCompileProcessor(PostCompileProcessor)}.
 */
public class PatternLayoutBase_setPostCompileProcessor_3_STest {

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} required for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the actual contents are irrelevant for this test.
            return new HashMap<>();
        }

        @Override
        public String doLayout(String event) {
            // No actual layout needed for this test.
            return null;
        }
    }

    @Test
    public void testSetPostCompileProcessor() throws Exception {
        // Arrange: create a layout instance and a mock PostCompileProcessor.
        TestPatternLayout layout = new TestPatternLayout();
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor =
                (PostCompileProcessor<String>) Mockito.mock(PostCompileProcessor.class);

        // Use reflection to access the private field that stores the processor.
        Field field = PatternLayoutBase.class.getDeclaredField("postCompileProcessor");
        field.setAccessible(true);

        // Pre‑condition: the field should be null before we set it.
        assertNull("postCompileProcessor should be null before setting", field.get(layout));

        // Act: set the processor via the public API.
        layout.setPostCompileProcessor(mockProcessor);

        // Assert: the internal field now references the mock we supplied.
        Object stored = field.get(layout);
        assertSame(
                "postCompileProcessor should reference the processor set via setPostCompileProcessor",
                mockProcessor,
                stored);
    }
}
