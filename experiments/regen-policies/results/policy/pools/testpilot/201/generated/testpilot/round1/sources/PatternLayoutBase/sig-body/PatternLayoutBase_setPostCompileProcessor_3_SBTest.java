package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PatternLayoutBase_setPostCompileProcessor_3_SBTest {

    @Test
    public void testSetPostCompileProcessor() {
        // Arrange: create a concrete PatternLayout instance and a mock PostCompileProcessor
        PatternLayout<String> layout = new PatternLayout<>();
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = (PostCompileProcessor<String>) Mockito.mock(PostCompileProcessor.class);

        // Act: set the mock processor, define a simple pattern and start the layout
        layout.setPostCompileProcessor(mockProcessor);
        layout.setPattern("%msg"); // simple pattern that will be parsed
        layout.start();

        // Assert: the mock processor's process method should have been invoked exactly once
        verify(mockProcessor, times(1)).process(any(Node.class));

        // Additionally, ensure the layout started without errors
        assertTrue("Layout should be started", layout.isStarted());
    }
}
