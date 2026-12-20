package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests the {@code setPostCompileProcessor} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_setPostCompileProcessor_3_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} that simply appends the
     * supplied event to the output buffer. This is sufficient to trigger the compilation
     * process (and therefore the invocation of the post‑compile processor) without pulling
     * in the full Logback conversion machinery.
     */
    private static class SimpleStringLayout extends PatternLayoutBase<String> {

        @Override
        protected void writeLoopOnConverters(StringBuilder sbuf, String event) {
            // Very simple conversion: just write the raw event string.
            sbuf.append(event);
        }

        /**
         * {@link PatternLayoutBase} requires subclasses to provide a map of default
         * converters. For this test we do not need any converters, so we return an empty map.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @Test
    public void testSetPostCompileProcessor() {
        // Arrange --------------------------------------------------------------
        Context context = new ContextBase();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.setContext(context);
        layout.setPattern("%msg"); // any non‑empty pattern forces compilation

        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor =
                (PostCompileProcessor<String>) Mockito.mock(PostCompileProcessor.class);
        layout.setPostCompileProcessor(mockProcessor);

        // Act ------------------------------------------------------------------
        layout.start(); // triggers pattern compilation and should invoke the processor

        // Assert ---------------------------------------------------------------
        // Verify that the processor's process method was called exactly once with the
        // expected Context and the list of converters produced by the compilation step.
        Mockito.verify(mockProcessor, Mockito.times(1))
               .process(eq(context), anyList());

        // The layout should be started after a successful compilation.
        assertTrue("Layout should be started after setting a post‑compile processor", layout.isStarted());
    }
}
