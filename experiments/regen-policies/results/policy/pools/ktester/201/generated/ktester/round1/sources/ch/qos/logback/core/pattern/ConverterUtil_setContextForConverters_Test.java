package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class ConverterUtil_setContextForConverters_Test {

    private Context context;

    /**
     * A concrete {@link CompositeConverter} that holds a child converter.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        TestCompositeConverter(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        protected String transform(Object event, String in) {
            // Not used in this test
            return null;
        }
    }

    /**
     * Simple converter that does **not** implement {@link ContextAware}.
     */
    private static class NonAwareConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Simple converter that does **not** implement {@link ContextAware}.
     */
    private static class SimpleConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Converter that implements {@link ContextAware} and stores the supplied context.
     */
    private static class ContextAwareConverter extends Converter<Object> implements ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

//         @Override
//         public void setName(String name) {
//         }

//         @Override
//         public String getName() {
//             return null;
//         }

        @Override
        public void addStatus(Status status) {
            // <-- added implementation
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Composite converter that holds a child converter (does **not** implement ContextAware).
     */
    private static class CompositeConverterWithChild extends CompositeConverter<Object> {

        CompositeConverterWithChild(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        protected String transform(Object event, String in) {
            // not used in tests
            return null;
        }
    }

    /**
     * Composite converter that also implements {@link ContextAware}.
     */
    private static class ContextAwareCompositeConverter extends CompositeConverter<Object> implements ContextAware {

        private Context context;

        ContextAwareCompositeConverter(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        protected String transform(Object event, String in) {
            return null;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

//         @Override
//         public void setName(String name) {
//         }

//         @Override
//         public String getName() {
//             return null;
//         }

        @Override
        public void addStatus(Status status) {
            // <-- added implementation
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Converter that throws an exception from {@code setContext}.
     */
    private static class ThrowingContextAwareConverter extends ContextAwareConverter {

        @Override
        public void setContext(Context context) {
            throw new IllegalStateException("forced exception");
        }
    }

    /**
     * The original lightweight converters used by the first tests.
     */
    private static class TestConverter extends Converter<Object> implements ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

//         @Override
//         public void setName(String name) {
//         }

//         @Override
//         public String getName() {
//             return null;
//         }

        @Override
        public void addStatus(Status status) {
            // <-- added implementation
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation – it is lightweight.
        context = new ContextBase();
    }

    /**
     * Verifies that {@code setContextForConverters} walks the whole converter
     * chain (including nested composite converters) and sets the supplied
     * {@link Context} on every {@link ContextAware} element.
     */
    @Test
    void shouldSetContextOnAllConvertersInChain() {
        // Build a chain:
        // head -> simple1 -> composite(child -> simple2) -> simple3
        TestConverter simple1 = new TestConverter();
        TestConverter simple2 = new TestConverter();
        TestConverter simple3 = new TestConverter();
        TestCompositeConverter composite = new TestCompositeConverter(simple2);
        // link the chain: head -> simple1 -> composite -> simple3
        TestConverter head = new TestConverter();
        head.setNext(simple1);
        simple1.setNext(composite);
        composite.setNext(simple3);
        // Pre‑condition: no converter has a context yet.
        assertAll(() -> assertNull(head.getContext()), () -> assertNull(simple1.getContext()), () -> assertNull(simple2.getContext()), () -> assertNull(simple3.getContext()));
        // Exercise the method under test.
        ConverterUtil.setContextForConverters(context, head);
        // Verify that every ContextAware converter now holds the supplied context.
        assertAll(() -> assertSame(context, head.getContext()), () -> assertSame(context, simple1.getContext()), () -> assertSame(context, simple2.getContext()), () -> assertSame(context, simple3.getContext()));
    }

    /**
     * When the supplied head is {@code null} the method should simply return
     * without throwing any exception.
     */
    @Test
    void shouldHandleNullHeadGracefully() {
        // No exception should be thrown.
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(context, null));
    }

    /**
     * A converter that does **not** implement {@link ContextAware} should be
     * ignored by the utility method. This test creates such a converter by
     * extending {@link Converter} directly.
     */
    @Test
    void shouldIgnoreNonContextAwareConverters() {
        NonAwareConverter nonAware = new NonAwareConverter();
        TestConverter aware = new TestConverter();
        nonAware.setNext(aware);
        // Run the utility.
        ConverterUtil.setContextForConverters(context, nonAware);
        // The aware converter must have received the context; the non‑aware one
        // simply cannot be queried, so we just ensure no exception was thrown.
        assertSame(context, aware.getContext());
    }

    /**
     * Group: Null head handling (already covered) – also test both args null.
     */
    @Test
    void shouldHandleBothContextAndHeadNullGracefully() {
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(null, null));
    }

    /**
     * Group: Single non‑ContextAware, non‑Composite converter.
     */
    @Test
    void shouldDoNothingForSingleNonContextAwareConverter() {
        SimpleConverter simple = new SimpleConverter();
        // No ContextAware, so nothing to verify – just ensure no exception.
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(context, simple));
    }

    /**
     * Group: Single ContextAware converter (no Composite).
     */
    @Test
    void shouldSetContextOnSingleContextAwareConverter() {
        ContextAwareConverter ca = new ContextAwareConverter();
        ConverterUtil.setContextForConverters(context, ca);
        assertSame(context, ca.getContext(), "Context should be set on the sole ContextAware converter");
    }

    /**
     * Group: Composite converter with a child that is ContextAware.
     */
    @Test
    void shouldSetContextOnCompositeAndChildWhenChildIsContextAware() {
        ContextAwareConverter child = new ContextAwareConverter();
        CompositeConverterWithChild composite = new CompositeConverterWithChild(child);
        // Composite itself does NOT implement ContextAware.
        ConverterUtil.setContextForConverters(context, composite);
        // Composite should not have a context (no way to query), child must have it.
        assertSame(context, child.getContext(), "Child ContextAware converter should receive the context");
    }

    /**
     * Group: Null context handling.
     */
    @Test
    void shouldAcceptNullContextAndSetItOnContextAwareConverters() {
        ContextAwareConverter ca = new ContextAwareConverter();
        // Pre‑set a non‑null context to ensure it gets overwritten with null.
        ca.setContext(new ContextBase());
        ConverterUtil.setContextForConverters(null, ca);
        assertNull(ca.getContext(), "Context should be set to null on the converter");
    }

    /**
     * Group: Composite converter with null child.
     */
    @Test
    void shouldHandleCompositeWithNullChildGracefully() {
        CompositeConverterWithChild composite = new CompositeConverterWithChild(null);
        // Composite does not implement ContextAware, so only verify no exception.
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(context, composite));
    }

    /**
     * Group: Composite converter that also implements ContextAware.
     */
    @Test
    void shouldSetContextOnCompositeThatIsAlsoContextAware() {
        ContextAwareConverter child = new ContextAwareConverter();
        ContextAwareCompositeConverter composite = new ContextAwareCompositeConverter(child);
        ConverterUtil.setContextForConverters(context, composite);
        assertSame(context, composite.getContext(), "Composite (ContextAware) should receive the context");
        assertSame(context, child.getContext(), "Child ContextAware should also receive the context");
    }

    /**
     * Group: Deep nested composite hierarchy.
     */
    @Test
    void shouldPropagateContextThroughDeepNestedCompositeHierarchy() {
        ContextAwareConverter innermost = new ContextAwareConverter();
        CompositeConverterWithChild inner = new CompositeConverterWithChild(innermost);
        CompositeConverterWithChild outer = new CompositeConverterWithChild(inner);
        ConverterUtil.setContextForConverters(context, outer);
        assertSame(context, innermost.getContext(), "Innermost ContextAware should receive the context");
        // inner and outer are not ContextAware, nothing else to assert.
    }

    /**
     * Group: Chain with intermediate null next element.
     */
    @Test
    void shouldStopTraversalWhenEncounteringNullNext() {
        // head (ContextAware) -> null next; another converter exists but is not linked.
        ContextAwareConverter head = new ContextAwareConverter();
        // not linked
        SimpleConverter orphan = new SimpleConverter();
        // explicit null next
        head.setNext(null);
        // Run utility on the head only.
        ConverterUtil.setContextForConverters(context, head);
        assertSame(context, head.getContext(), "Head should receive the context");
        // Orphan should stay untouched (no way to query), just ensure no exception.
    }

    /**
     * Group: Context replacement on already set ContextAware converter.
     */
    @Test
    void shouldOverwriteExistingContextOnContextAwareConverter() {
        Context oldCtx = mock(Context.class);
        Context newCtx = mock(Context.class);
        ContextAwareConverter ca = new ContextAwareConverter();
        ca.setContext(oldCtx);
        ConverterUtil.setContextForConverters(newCtx, ca);
        assertSame(newCtx, ca.getContext(), "Existing context should be overwritten with the new one");
    }

    /**
     * Group: ContextAware setContext throws RuntimeException.
     */
    @Test
    void shouldPropagateExceptionFromContextAwareSetContext() {
        ThrowingContextAwareConverter throwing = new ThrowingContextAwareConverter();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConverterUtil.setContextForConverters(context, throwing));
        assertEquals("forced exception", ex.getMessage());
    }
}