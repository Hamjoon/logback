package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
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

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link PatternLayoutBase#setPostCompileProcessor(PostCompileProcessor)}.
 */
public class PatternLayoutBase_setPostCompileProcessor_3_STest {

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} that exposes the
     * protected {@code postCompileProcessor} field via a public getter.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        /** No converters needed for this test – return an empty map. */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        /** No converter suppliers needed for this test – return an empty map. */
        @Override
        public Map<String, ConverterSupplierByClassName> getDefaultConverterSupplierMap() {
            return new HashMap<>();
        }

        @Override
        public String doLayout(String event) {
            // Not used in this test.
            return event;
        }

        /** Expose the protected field for verification. */
        public PostCompileProcessor<String> getPostCompileProcessor() {
            return this.postCompileProcessor;
        }
    }

    @Test
    public void testSetPostCompileProcessor() {
        // Arrange: create the layout and a mock PostCompileProcessor.
        TestPatternLayout layout = new TestPatternLayout();
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = Mockito.mock(PostCompileProcessor.class);

        // Act: set the processor.
        layout.setPostCompileProcessor(mockProcessor);

        // Assert: the internal field should reference the mock we supplied.
        assertSame(
                "The postCompileProcessor should be the one that was set",
                mockProcessor,
                layout.getPostCompileProcessor()
        );

        // Act again: set a null processor.
        layout.setPostCompileProcessor(null);

        // Assert: the field should now be null.
        assertNull(
                "The postCompileProcessor should be null after setting null",
                layout.getPostCompileProcessor()
        );
    }
}
