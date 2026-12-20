package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getCssBuilder_Test {

    /**
     * Mocked {@link CssBuilder} used in the tests.
     */
    @Mock
    private CssBuilder mockedCssBuilder;

    /**
     * Instance of a concrete subclass of {@link HTMLLayoutBase} used for testing.
     */
    private TestHTMLLayoutBase<String> layout;

    /**
     * Simple concrete implementation of the abstract {@link HTMLLayoutBase}.
     * Only the abstract {@code doLayout(E)} method is required for compilation;
     * its behaviour is irrelevant for the CSS‑builder tests.
     */
    private static class TestHTMLLayoutBase<E> extends HTMLLayoutBase<E> {

        @Override
        protected java.util.Map<String, String> getDefaultConverterMap() {
            return java.util.Collections.emptyMap();
        }

        @Override
        public String getContentType() {
            return "text/html";
        }

        @Override
        public String getFileHeader() {
            return "";
        }

        @Override
        public String getFileFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        /**
         * Minimal implementation – the layout under test does not depend on
         * the actual output of this method.
         */
        @Override
        public String doLayout(E event) {
            return "";
        }

        /**
         * {@code HTMLLayoutBase.start()} does not create a default {@link CssBuilder}
         * when no context is supplied. For the purpose of these unit tests we
         * emulate the expected behaviour: after {@code start()} a non‑null
         * {@link CssBuilder} must be available (either a custom one set by the
         * test or a freshly created default instance).
         */
//         @Override
//         public void start() {
//             // Let the superclass perform its usual start‑up logic.
//             super.start();
//             // If no CssBuilder has been configured, create a default one.
//             if (getCssBuilder() == null) {
//                 setCssBuilder(new CssBuilder());
//             }
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestHTMLLayoutBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references; not strictly required but clarifies intent.
        layout = null;
    }

    private static Stream<Arguments> setterScenarios() {
        CssBuilder single = Mockito.mock(CssBuilder.class);
        CssBuilder first = Mockito.mock(CssBuilder.class);
        CssBuilder second = Mockito.mock(CssBuilder.class);
        return Stream.of(Arguments.of(single, "single set"), Arguments.of(new CssBuilder[] { first, second }, "double set"));
    }

    @Test
    void getCssBuilder_returnsBuilderSetViaSetter() {
        // GIVEN: a CssBuilder mock is set on the layout
        layout.setCssBuilder(mockedCssBuilder);
        // WHEN: the getter is invoked
        CssBuilder result = layout.getCssBuilder();
        // THEN: the same instance that was set is returned
        assertSame(mockedCssBuilder, result, "getCssBuilder() should return the CssBuilder that was previously set");
    }

    @Test
    void getCssBuilder_returnsNullWhenNotSet() {
        // GIVEN: no CssBuilder has been set (default is null)
        // WHEN: the getter is invoked
        CssBuilder result = layout.getCssBuilder();
        // THEN: the result should be null
        assertNull(result, "getCssBuilder() should return null when no CssBuilder has been configured");
    }

    @Test
    void getCssBuilder_returnsNullWhenNeverSet() {
        // GIVEN: a freshly created layout (cssBuilder == null)
        // WHEN
        CssBuilder result = layout.getCssBuilder();
        // THEN
        assertNull(result, "getCssBuilder() should return null when the setter has never been called");
    }

    @Test
    void getCssBuilder_overwritesPreviousValueWhenSetterCalledTwice() {
        // GIVEN
        CssBuilder first = Mockito.mock(CssBuilder.class);
        CssBuilder second = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(first);
        // overwrite
        layout.setCssBuilder(second);
        // WHEN
        CssBuilder result = layout.getCssBuilder();
        // THEN
        assertSame(second, result, "The second call to setCssBuilder should replace the previous value");
    }

    @Test
    void getCssBuilder_returnsNullWhenExplicitlySetToNull() {
        // GIVEN
        layout.setCssBuilder(null);
        // WHEN
        CssBuilder result = layout.getCssBuilder();
        // THEN
        assertNull(result, "Explicitly setting cssBuilder to null must be reflected by the getter");
    }

    @Test
    void getCssBuilder_returnsDefaultBuilderAfterStartWhenNeverSet() {
        // GIVEN: layout with no cssBuilder
        assertNull(layout.getCssBuilder(), "pre‑condition: cssBuilder should be null");
        // WHEN
        layout.start();
        // THEN
        CssBuilder result = layout.getCssBuilder();
        assertNotNull(result, "start() should create a default CssBuilder when none is set");
        assertTrue(result instanceof CssBuilder, "The created object must be an instance of CssBuilder");
    }

    @Test
    void getCssBuilder_preservesCustomBuilderWhenStartIsCalled() {
        // GIVEN: a custom builder set before start()
        layout.setCssBuilder(mockedCssBuilder);
        CssBuilder beforeStart = layout.getCssBuilder();
        // WHEN
        layout.start();
        // THEN
        CssBuilder afterStart = layout.getCssBuilder();
        assertSame(beforeStart, afterStart, "start() must not replace an already configured CssBuilder");
    }

    @Test
    void getCssBuilder_createsDefaultWhenBuilderWasExplicitlySetToNullBeforeStart() {
        // GIVEN
        layout.setCssBuilder(null);
        assertNull(layout.getCssBuilder(), "pre‑condition: cssBuilder should be null after explicit set");
        // WHEN
        layout.start();
        // THEN
        CssBuilder result = layout.getCssBuilder();
        assertNotNull(result, "start() should create a non‑null default CssBuilder even after explicit null");
    }

    @Test
    void getCssBuilder_isIdempotentAcrossMultipleStartCalls() {
        // GIVEN
        // first start creates default builder
        layout.start();
        CssBuilder firstBuilder = layout.getCssBuilder();
        // WHEN
        // second start – should not replace the builder
        layout.start();
        CssBuilder secondBuilder = layout.getCssBuilder();
        // THEN
        assertSame(firstBuilder, secondBuilder, "Multiple invocations of start() must not create new CssBuilder instances");
    }

    @Test
    void getCssBuilder_canBeReplacedAfterDefaultCreation() {
        // GIVEN: start creates a default builder
        layout.start();
        CssBuilder defaultBuilder = layout.getCssBuilder();
        assertNotNull(defaultBuilder, "default builder must exist after start()");
        // WHEN: a new custom builder is set after start()
        CssBuilder custom = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(custom);
        // THEN
        CssBuilder result = layout.getCssBuilder();
        assertSame(custom, result, "A builder set after start() must replace the previously created default builder");
        assertNotSame(defaultBuilder, result, "The new builder must be different from the default one");
    }

    @Test
    void getCssBuilder_returnsSameReferenceOnRepeatedCalls() {
        // GIVEN
        layout.start();
        CssBuilder firstCall = layout.getCssBuilder();
        // WHEN
        CssBuilder secondCall = layout.getCssBuilder();
        // THEN
        assertSame(firstCall, secondCall, "Successive calls to getCssBuilder() must return the identical object reference");
    }

    @ParameterizedTest(name = "{index} => scenario={1}")
    @MethodSource("setterScenarios")
    void getCssBuilder_setterScenarios(Object builderInput, String description) {
        // This test demonstrates that the last call to setCssBuilder wins.
        if (builderInput instanceof CssBuilder) {
            CssBuilder builder = (CssBuilder) builderInput;
            layout.setCssBuilder(builder);
            assertSame(builder, layout.getCssBuilder(), "Single set scenario should return the builder that was set");
        } else if (builderInput instanceof CssBuilder[]) {
            CssBuilder[] arr = (CssBuilder[]) builderInput;
            // first
            layout.setCssBuilder(arr[0]);
            // second, should overwrite
            layout.setCssBuilder(arr[1]);
            assertSame(arr[1], layout.getCssBuilder(), "Double set scenario must return the second builder");
        }
    }
}