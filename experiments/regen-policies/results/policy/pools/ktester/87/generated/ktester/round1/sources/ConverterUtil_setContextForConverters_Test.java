package ch.qos.logback.core.pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class ConverterUtil_setContextForConverters_Test {

    private static Context context;

    /**
     * Simple {@link Context} implementation that carries a name for identification.
     */
    private static class TestContext extends ContextBase {

        TestContext(String name) {
            setName(name);
        }
    }

    /**
     * A converter that also implements {@link ContextAware}.
     */
    private static class ContextAwareConverter<E> extends Converter<E> implements ContextAware {

        private Context storedContext;

        @Override
        public void setContext(Context context) {
            if (context == null) {
                throw new NullPointerException("Context must not be null");
            }
            this.storedContext = context;
        }

        @Override
        public Context getContext() {
            return storedContext;
        }

        // -----------------------------------------------------------------
        // Converter<E> requires an implementation of the abstract convert method.
        // For the purposes of these tests the actual conversion logic is irrelevant,
        // so we simply return null.
        // -----------------------------------------------------------------
        @Override
        public String convert(E event) {
            return null;
        }

        // -----------------------------------------------------------------
        // ContextAware defines a number of logging helper methods.  They are
        // irrelevant for the tests, so we provide empty implementations.
        // -----------------------------------------------------------------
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

        @Override
        public void addStatus(Status status) {
        }

        // Some Logback versions also declare a two‑argument overload.
//         @Override
//         public void addStatus(Status status, Throwable t) {
//         }

        // The abstract methods of Converter are not used in these tests.
        // They are provided without the @Override annotation to avoid compilation
        // errors in case the underlying Logback version does not declare them.
        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return "ContextAwareConverter";
        }
    }

    /**
     * Minimal concrete {@link CompositeConverter}.  It stores a child converter
     * (which may be {@code null}) and implements {@link ContextAware}.
     */
    private static class CompositeTestConverter<E> extends CompositeConverter<E> implements ContextAware {

        private Context storedContext;

        /**
         * Creates a composite with the given child (may be {@code null}).
         */
        CompositeTestConverter(Converter<E> child) {
            this.childConverter = child;
        }

        @Override
        public void setContext(Context context) {
            if (context == null) {
                throw new NullPointerException("Context must not be null");
            }
            this.storedContext = context;
        }

        @Override
        public Context getContext() {
            return storedContext;
        }

        // The abstract {@code transform} method is irrelevant for the tests.
        @Override
        protected String transform(E event, String in) {
            return in;
        }

        // -----------------------------------------------------------------
        // ContextAware helper methods – empty implementations for the test.
        // -----------------------------------------------------------------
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

        @Override
        public void addStatus(Status status) {
        }

//         @Override
//         public void addStatus(Status status, Throwable t) {
//         }

        // Same reasoning as in {@link ContextAwareConverter}: we provide these
        // methods without @Override to stay compatible with different Logback versions.
        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return "CompositeTestConverter";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a simple concrete Context implementation
        context = new ContextBase();
    }

    /**
     * Verifies that the context is set on every {@link ContextAware} converter
     * in the chain, including the child of a {@link CompositeConverter}.
     */
    @Test
    void shouldSetContextOnAllConvertersInChain() {
        // --- arrange ---------------------------------------------------------
        // leaf converter (no next)
        @SuppressWarnings("unchecked")
        Converter<Object> leaf = mock(Converter.class);
        // make leaf a ContextAware (Converter already implements it)
        // no need to stub anything else; getNext() returns null by default
        when(((Converter<Object>) leaf).getNext()).thenReturn(null);
        // composite converter that holds the leaf as its child
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> composite = mock(CompositeConverter.class);
        // expose the public field childConverter
        composite.childConverter = leaf;
        // composite has no further next element
        when(((Converter<Object>) composite).getNext()).thenReturn(null);
        // head converter whose next element is the composite
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(((Converter<Object>) head).getNext()).thenReturn(composite);
        // --- act -------------------------------------------------------------
        ConverterUtil.setContextForConverters(context, head);
        // --- assert ----------------------------------------------------------
        // head should receive the context
        verify((ContextAware) head, times(1)).setContext(context);
        // composite should receive the context (it is also ContextAware)
        verify((ContextAware) composite, times(1)).setContext(context);
        // leaf should receive the context
        verify((ContextAware) leaf, times(1)).setContext(context);
    }

    /**
     * When the supplied head is {@code null} the method must simply return
     * without throwing any exception.
     */
    @Test
    void shouldDoNothingWhenHeadIsNull() {
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(context, null));
    }

    /**
     * Recursion must propagate through multiple levels of {@link CompositeConverter},
     * ensuring every {@link ContextAware} converter in the hierarchy receives the
     * supplied context.
     */
    @Test
    void shouldSetContextOnAllConvertersInNestedCompositeChain() {
        // --- arrange ---------------------------------------------------------
        TestContext testCtx = new TestContext("ctx5");
        // innermost leaf that is ContextAware
        ContextAwareConverter<Object> leaf = new ContextAwareConverter<>();
        // inner composite wrapping the leaf
        CompositeTestConverter<Object> inner = new CompositeTestConverter<>(leaf);
        // outer composite wrapping the inner composite
        CompositeTestConverter<Object> outer = new CompositeTestConverter<>(inner);
        // --- act -------------------------------------------------------------
        ConverterUtil.setContextForConverters(testCtx, outer);
        // --- assert ----------------------------------------------------------
        assertSame(testCtx, outer.getContext(), "Outer composite should have received the context");
        assertSame(testCtx, inner.getContext(), "Inner composite should have received the context");
        assertSame(testCtx, leaf.getContext(), "Leaf ContextAware converter should have received the context");
    }

    /**
     * When the provided {@link Context} is {@code null}, the concrete
     * {@link ContextAware} implementation throws a {@link NullPointerException}.
     * The utility method simply propagates that exception.
     */
    @Test
    void shouldThrowNPEWhenContextIsNull_onContextAwareConverter() {
        // --- arrange ---------------------------------------------------------
        ContextAwareConverter<Object> leaf = new ContextAwareConverter<>();
        // --- act & assert ----------------------------------------------------
        assertThrows(NullPointerException.class, () -> ConverterUtil.setContextForConverters(null, leaf), "Calling with a null Context must result in NPE");
    }

    /**
     * Same as the previous test but the head of the chain is a
     * {@link CompositeConverter}.  The NPE originates from the leaf
     * {@link ContextAwareConverter} that receives the null context.
     */
    @Test
    void shouldThrowNPEWhenContextIsNull_onCompositeConverter() {
        // --- arrange ---------------------------------------------------------
        ContextAwareConverter<Object> leaf = new ContextAwareConverter<>();
        CompositeTestConverter<Object> composite = new CompositeTestConverter<>(leaf);
        // --- act & assert ----------------------------------------------------
        assertThrows(NullPointerException.class, () -> ConverterUtil.setContextForConverters(null, composite), "Null context should propagate to child and cause NPE");
    }

    /**
     * A converter chain that forms a cycle (A → B → A) should cause infinite
     * recursion and eventually a {@link StackOverflowError}.
     *
     * <p>We use Mockito to create two mock converters that also implement
     * {@link ContextAware}.  Their {@code setContext} methods are stubbed to
     * do nothing so that the error originates from the recursive traversal,
     * not from a NPE.
     */
    @Test
    void shouldThrowStackOverflowErrorWhenChainIsCyclic() {
        // --- arrange ---------------------------------------------------------
        TestContext testCtx = new TestContext("ctx-cycle");
        // Create mocks that implement both Converter and ContextAware
        Converter<Object> a = mock(Converter.class, withSettings().extraInterfaces(ContextAware.class));
        Converter<Object> b = mock(Converter.class, withSettings().extraInterfaces(ContextAware.class));
        // Build the cycle: a -> b -> a
        when(a.getNext()).thenReturn(b);
        when(b.getNext()).thenReturn(a);
        // Stub setContext to avoid NPE before recursion occurs
        doNothing().when((ContextAware) a).setContext(any());
        doNothing().when((ContextAware) b).setContext(any());
        // --- act & assert ----------------------------------------------------
        assertThrows(StackOverflowError.class, () -> ConverterUtil.setContextForConverters(testCtx, a), "A cyclic chain must eventually overflow the stack");
    }

    /**
     * A {@link CompositeConverter} whose {@code childConverter} points back to
     * an ancestor creates a recursion cycle similar to the previous test.
     */
    @Test
    void shouldThrowStackOverflowErrorWhenCompositeChildCreatesCycle() {
        // --- arrange ---------------------------------------------------------
        TestContext testCtx = new TestContext("ctx-cycle");
        CompositeTestConverter<Object> composite = new CompositeTestConverter<>(null);
        // Introduce a cycle: the child points to the composite itself
        composite.childConverter = composite;
        // --- act & assert ----------------------------------------------------
        assertThrows(StackOverflowError.class, () -> ConverterUtil.setContextForConverters(testCtx, composite), "Composite child cycle must result in StackOverflowError");
    }

    /**
     * A {@link CompositeConverter} with a {@code null} {@code childConverter}
     * should be ignored safely – the method must not throw any exception.
     */
    @Test
    void shouldNotThrowWhenCompositeHasNullChild() {
        // --- arrange ---------------------------------------------------------
        TestContext testCtx = new TestContext("ctx-null-child");
        CompositeTestConverter<Object> composite = new CompositeTestConverter<>(null);
        // --- act & assert ----------------------------------------------------
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(testCtx, composite), "Null childConverter should be tolerated without exception");
    }
}