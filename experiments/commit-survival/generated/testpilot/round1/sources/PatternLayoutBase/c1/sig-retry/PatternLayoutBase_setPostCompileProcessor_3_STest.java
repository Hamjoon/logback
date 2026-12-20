package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests that {@link PatternLayoutBase#setPostCompileProcessor(PostCompileProcessor)} correctly stores
 * the processor and that it is invoked during the layout start‑up (i.e. after the pattern is compiled).
 *
 * This version does not rely on the {@code logback‑classic} module. Instead it uses a tiny concrete
 * subclass of {@link PatternLayoutBase} that works with {@code Object} events.
 */
public class PatternLayoutBase_setPostCompileProcessor_3_STest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} that works with {@code Object}
     * events. The {@code doLayout} method is irrelevant for this test – it only needs to be present
     * so that the class can be instantiated.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No real formatting needed for the test
            return "";
        }
    }

    @Test
    public void testSetPostCompileProcessor() {
        // Arrange: create a concrete PatternLayout (which extends PatternLayoutBase)
        SimplePatternLayout layout = new SimplePatternLayout();
        layout.setContext(new ContextBase());
        layout.setPattern("%msg"); // a simple pattern that will be compiled

        // Create a mock PostCompileProcessor
        @SuppressWarnings("unchecked")
        PostCompileProcessor<Object> mockProcessor =
                (PostCompileProcessor<Object>) Mockito.mock(PostCompileProcessor.class);

        // Act: set the processor and start the layout (which triggers compilation)
        layout.setPostCompileProcessor(mockProcessor);
        layout.start();

        // Assert: the processor's process method should have been called exactly once
        Mockito.verify(mockProcessor, Mockito.times(1))
                .process(Mockito.<Node>any());

        // Also verify that the layout reports being started
        assertTrue("Layout should be started after start()", layout.isStarted());
    }
}
