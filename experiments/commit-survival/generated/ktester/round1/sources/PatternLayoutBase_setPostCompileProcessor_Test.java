package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setPostCompileProcessor_Test {

    /**
     * Concrete subclass used only for testing the protected members of {@link PatternLayoutBase}.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        /**
         * Expose the protected {@code postCompileProcessor} for verification.
         */
        public PostCompileProcessor<String> getPostCompileProcessor() {
            return this.postCompileProcessor;
        }

        /**
         * Minimal implementation required by {@link Layout}.
         */
        @Override
        public String doLayout(String event) {
            // The actual layout logic is irrelevant for the tests that focus on the setter.
            return "";
        }
    }

    /**
     * Simple dummy implementation of {@link PostCompileProcessor} used in several tests.
     */
    private static class DummyPostCompileProcessor implements PostCompileProcessor<String> {

        /**
         * The current Logback API expects a {@link Context} argument.
         */
        @Override
        public void process(Context context, Converter<String> head) {
            // No‑op – the processor does nothing; we only need an instance to store.
        }
    }

    @Test
    void setPostCompileProcessor_assignsProcessor() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = mock(PostCompileProcessor.class);
        // WHEN
        layout.setPostCompileProcessor(mockProcessor);
        // THEN
        assertSame(mockProcessor, layout.getPostCompileProcessor(), "The postCompileProcessor field should be set to the supplied instance.");
    }

    @Test
    void setPostCompileProcessor_assignsNonNullProcessor() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        // WHEN
        layout.setPostCompileProcessor(processor);
        // THEN
        assertSame(processor, layout.getPostCompileProcessor(), "The postCompileProcessor field should hold the exact instance that was passed.");
    }

    @Test
    void setPostCompileProcessor_assignsNullProcessor() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        // pre‑populate with a non‑null value to ensure it gets cleared
        layout.setPostCompileProcessor(new DummyPostCompileProcessor());
        // WHEN
        layout.setPostCompileProcessor(null);
        // THEN
        assertNull(layout.getPostCompileProcessor(), "Passing null to the setter must clear the postCompileProcessor field.");
    }

    @Test
    void setPostCompileProcessor_multipleCalls_overwritesPrevious() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        DummyPostCompileProcessor first = new DummyPostCompileProcessor();
        DummyPostCompileProcessor second = new DummyPostCompileProcessor();
        // WHEN
        layout.setPostCompileProcessor(first);
        layout.setPostCompileProcessor(second);
        // THEN
        assertSame(second, layout.getPostCompileProcessor(), "The second call should replace the processor stored by the first call.");
        assertNotSame(first, layout.getPostCompileProcessor(), "The first processor must no longer be referenced.");
    }

    @Test
    void setPostCompileProcessor_overrideWithNull_clearsField() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        DummyPostCompileProcessor initial = new DummyPostCompileProcessor();
        layout.setPostCompileProcessor(initial);
        // WHEN
        layout.setPostCompileProcessor(null);
        // THEN
        assertNull(layout.getPostCompileProcessor(), "After setting a valid processor and then null, the field must be null.");
    }

    @Test
    void setPostCompileProcessor_referenceIntegrity_isUnchangedAfterVariableReassign() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        layout.setPostCompileProcessor(processor);
        // keep the original
        DummyPostCompileProcessor originalReference = processor;
        // Reassign the local variable to a new instance (should not affect the stored reference)
        processor = new DummyPostCompileProcessor();
        // THEN
        assertSame(originalReference, layout.getPostCompileProcessor(), "The stored reference must remain the original instance even if the external variable is reassigned.");
    }

    @Test
    void setPostCompileProcessor_idempotent_sameInstanceRepeatedly() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        // WHEN: call the setter twice with the same instance
        layout.setPostCompileProcessor(processor);
        layout.setPostCompileProcessor(processor);
        // THEN
        assertSame(processor, layout.getPostCompileProcessor(), "Repeatedly setting the same instance must leave the internal reference unchanged.");
    }

    @Test
    void setPostCompileProcessor_withMockImplementation_storesMockWithoutInteraction() {
        // GIVEN
        TestPatternLayoutBase layout = new TestPatternLayoutBase();
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = mock(PostCompileProcessor.class);
        // WHEN
        layout.setPostCompileProcessor(mockProcessor);
        // THEN
        assertSame(mockProcessor, layout.getPostCompileProcessor(), "The field must contain the exact mock instance supplied.");
        // The setter must not invoke any method on the mock.
        verifyNoInteractions(mockProcessor);
    }
}
