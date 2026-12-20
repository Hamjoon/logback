package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests that {@link PatternLayoutBase#setPostCompileProcessor(PostCompileProcessor)} correctly stores
 * the processor and that it is invoked during the layout start‑up (i.e. after the pattern is compiled).
 */
public class PatternLayoutBase_setPostCompileProcessor_3_STest {

    @Test
    public void testSetPostCompileProcessor() {
        // Arrange: create a concrete PatternLayout (which extends PatternLayoutBase)
        PatternLayout layout = new PatternLayout();
        layout.setContext(new ContextBase());
        layout.setPattern("%msg"); // a simple pattern that will be compiled

        // Create a mock PostCompileProcessor
        @SuppressWarnings("unchecked")
        PostCompileProcessor<ILoggingEvent> mockProcessor =
                (PostCompileProcessor<ILoggingEvent>) Mockito.mock(PostCompileProcessor.class);

        // Act: set the processor and start the layout (which triggers compilation)
        layout.setPostCompileProcessor(mockProcessor);
        layout.start();

        // Assert: the processor's process method should have been called exactly once
        Mockito.verify(mockProcessor, Mockito.times(1))
                .process(Mockito.<Node<ILoggingEvent>>any());

        // Also verify that the layout reports being started
        assertTrue("Layout should be started after start()", layout.isStarted());
    }
}
