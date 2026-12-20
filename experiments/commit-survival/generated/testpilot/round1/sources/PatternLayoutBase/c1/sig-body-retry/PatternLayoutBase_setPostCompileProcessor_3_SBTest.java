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

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#setPostCompileProcessor(PostCompileProcessor)}.
 */
public class PatternLayoutBase_setPostCompileProcessor_3_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} that exposes the
     * protected {@code postCompileProcessor} field for verification.
     */
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters needed for this test.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Layout is not exercised in this test; return an empty string.
            return "";
        }

        /** Expose the protected field for assertions. */
        PostCompileProcessor<Object> getPostCompileProcessor() {
            return this.postCompileProcessor;
        }
    }

    @Test
    public void testSetPostCompileProcessor() {
        // Arrange: create a layout instance and a mock processor.
        DummyPatternLayout layout = new DummyPatternLayout();
        @SuppressWarnings("unchecked")
        PostCompileProcessor<Object> mockProcessor = Mockito.mock(PostCompileProcessor.class);

        // Act: set the processor.
        layout.setPostCompileProcessor(mockProcessor);

        // Assert: the internal field should reference the mock we supplied.
        assertSame("The post‑compile processor should be stored correctly",
                mockProcessor, layout.getPostCompileProcessor());

        // Act: clear the processor by passing null.
        layout.setPostCompileProcessor(null);

        // Assert: the internal field should now be null.
        assertNull("The post‑compile processor should be cleared when null is supplied",
                layout.getPostCompileProcessor());
    }
}
