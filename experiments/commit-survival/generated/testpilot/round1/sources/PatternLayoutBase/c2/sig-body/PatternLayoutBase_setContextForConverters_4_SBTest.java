package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutBase#setContextForConverters(ch.qos.logback.core.pattern.Converter)}.
 */
public class PatternLayoutBase_setContextForConverters_4_SBTest {

    /**
     * Verifies that {@code setContextForConverters} propagates the layout's {@link Context}
     * to the supplied converter chain.
     */
    @Test
    public void testSetContextForConverters() {
        // Arrange: mock Context and a mock Converter chain head
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        Converter<Object> mockHead = (Converter<Object>) Mockito.mock(Converter.class);

        // Create a concrete PatternLayoutBase that returns the mocked Context
        TestPatternLayout layout = new TestPatternLayout(mockContext);

        // Act: invoke the protected method via the public wrapper in the test subclass
        layout.invokeSetContextForConverters(mockHead);

        // Assert: the converter's setContext method must have been called with the layout's context
        Mockito.verify(mockHead, Mockito.times(1)).setContext(mockContext);
        // No further interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockHead);
    }

    /**
     * Minimal concrete subclass exposing the protected {@code setContextForConverters}
     * method and supplying a controllable {@link Context}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        private final Context context;

        TestPatternLayout(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        /**
         * Public wrapper that forwards to the protected method under test.
         */
        void invokeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }
    }
}
