package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;

// needed for PostCompileProcessor implementation
@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setPostCompileProcessor_Test {

    private TestPatternLayoutBase<String> layout;

    @Mock
    private PostCompileProcessor<String> mockProcessor;

    /**
     * Concrete subclass used only for testing purposes.
     */
    private static class TestPatternLayoutBase<E> extends PatternLayoutBase<E> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // For the purpose of this test the default map can be empty.
            return Collections.emptyMap();
        }

        // The version of Logback used in this project declares an abstract
        // method getDefaultConverterMap(). Provide a trivial implementation
        // that returns an empty map.  The method in the superclass is public,
        // therefore we must keep the same visibility.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /**
         * Expose the protected field for verification.
         */
        public PostCompileProcessor<E> getPostCompileProcessor() {
            return this.postCompileProcessor;
        }

        // LayoutBase (a superclass of PatternLayoutBase) declares an abstract
        // doLayout(E) method.  The tests never invoke it, so a simple stub is
        // sufficient.
        @Override
        public String doLayout(E event) {
            return "";
        }
    }

    /**
     * Minimal dummy implementation of {@link PostCompileProcessor}.
     */
    private static class DummyPostCompileProcessor<E> implements PostCompileProcessor<E> {

        @Override
        public void process(Context context, Converter<E> head) {
            // No‑op – the processor does nothing for the purpose of the test.
        }
    }

    /**
     * A distinct subclass used to verify that concrete subclasses are handled correctly.
     */
    private static class SpecialPostCompileProcessor<E> extends DummyPostCompileProcessor<E> {
        // Inherits the no‑op implementation; the class exists solely for type‑distinction.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestPatternLayoutBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    private static Stream<Arguments> provideProcessorsForBasicFunctionality() {
        return Stream.of(Arguments.of(new DummyPostCompileProcessor<String>(), "Non‑null processor should be stored."), Arguments.of(null, "Null processor should clear the field."));
    }

    @Test
    void setPostCompileProcessor_assignsProcessor() {
        // GIVEN – a mock PostCompileProcessor (already injected by Mockito)
        // WHEN
        layout.setPostCompileProcessor(mockProcessor);
        // THEN
        assertSame(mockProcessor, layout.getPostCompileProcessor(), "The postCompileProcessor field should be set to the supplied instance");
    }

    @Test
    void setPostCompileProcessor_withNull_clearsProcessor() {
        // GIVEN
        layout.setPostCompileProcessor(mockProcessor);
        assertNotNull(layout.getPostCompileProcessor(), "Pre‑condition: processor should be set before clearing it");
        // WHEN
        layout.setPostCompileProcessor(null);
        // THEN
        assertNull(layout.getPostCompileProcessor(), "Setting a null processor should clear the postCompileProcessor field");
    }

    /* -------------------------------------------------------------
     *  Basic functionality – parameterised test
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => processor={0}")
    @MethodSource("provideProcessorsForBasicFunctionality")
    void setPostCompileProcessor_basicFunctionality(PostCompileProcessor<String> processor, String expectationDescription) {
        // WHEN – set the processor (may be null)
        layout.setPostCompileProcessor(processor);
        // THEN – the internal field must reflect the supplied value
        if (processor == null) {
            assertNull(layout.getPostCompileProcessor(), "When a null processor is supplied the internal field must be cleared.");
        } else {
            assertSame(processor, layout.getPostCompileProcessor(), "The stored processor should be the exact instance that was supplied.");
        }
    }

    /* -------------------------------------------------------------
     *  Multiple successive calls – ensure replacement works
     * ------------------------------------------------------------- */
    @Test
    void setPostCompileProcessor_multipleCallsReplacePrevious() {
        // GIVEN – two distinct processor instances
        DummyPostCompileProcessor<String> firstProcessor = new DummyPostCompileProcessor<>();
        DummyPostCompileProcessor<String> secondProcessor = new DummyPostCompileProcessor<>();
        // WHEN – first assignment
        layout.setPostCompileProcessor(firstProcessor);
        // THEN – field matches first instance
        assertSame(firstProcessor, layout.getPostCompileProcessor(), "After first call the field must reference the first processor.");
        // WHEN – second assignment
        layout.setPostCompileProcessor(secondProcessor);
        // THEN – field now references the second instance
        assertSame(secondProcessor, layout.getPostCompileProcessor(), "After second call the field must be replaced with the second processor.");
    }

    /* -------------------------------------------------------------
     *  Subclass handling – verify concrete subclass is stored unchanged
     * ------------------------------------------------------------- */
    @Test
    void setPostCompileProcessor_subclassHandling() {
        // GIVEN – a concrete subclass of PostCompileProcessor
        SpecialPostCompileProcessor<String> specialProcessor = new SpecialPostCompileProcessor<>();
        // WHEN
        layout.setPostCompileProcessor(specialProcessor);
        // THEN – the exact same object must be stored
        assertSame(specialProcessor, layout.getPostCompileProcessor(), "A concrete subclass instance should be stored without alteration.");
    }
}
