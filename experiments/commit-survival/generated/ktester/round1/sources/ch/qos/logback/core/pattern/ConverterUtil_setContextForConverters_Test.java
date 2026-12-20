package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class ConverterUtil_setContextForConverters_Test {

    private Context context;

    /* --------------------------------------------------------------------- *
     *  Minimal stub interfaces mirroring the Logback API (only needed members)
     * --------------------------------------------------------------------- */
    private interface Converter<E> {

        void start();

        void stop();

        boolean isStarted();

        void setNext(Converter<E> next);

        Converter<E> getNext();

        String convert(E event);
    }

    private interface CompositeConverter<E> extends Converter<E> {

        Converter<E> getChildConverter();

        String transform(E event, String in);
    }

    /**
     * Simple concrete {@link Converter}.
     */
//     private static class SimpleConverter<E> extends Converter<E> {

//         @Override
//         public String convert(E event) {
//             return null;
//         }

        // Life‑cycle methods are no‑ops for the test.
//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Simple concrete {@link CompositeConverter} that holds a single child.
     */
//     private static class SimpleCompositeConverter<E> extends CompositeConverter<E> {

        private final Converter<E> child;

        SimpleCompositeConverter(Converter<E> child) {
            this.child = child;
        }

//         @Override
//         public Converter<E> getChildConverter() {
//             return child;
//         }

//         @Override
//         public String transform(E event, String in) {
//             return in;
//         }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Simple {@link Converter} that does not add any extra behaviour.
     */
//     private static class SimpleNonAwareConverter<E> extends Converter<E> {

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Converter that counts how many times {@code setContext} has been called.
     */
//     private static class ContextAwareCountingConverter<E> extends Converter<E> {

        private int setContextCount = 0;

        private Context lastContext;

//         @Override
//         public void setContext(Context context) {
//             setContextCount++;
//             lastContext = context;
//             // delegate to the super implementation so that the context is stored
//             super.setContext(context);
//         }

        public int getSetContextCount() {
            return setContextCount;
        }

        public Context getLastContext() {
            return lastContext;
        }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Composite converter that does **not** implement any extra ContextAware logic.
     */
//     private static class SimpleCompositeNoAware<E> extends CompositeConverter<E> {

        private final Converter<E> child;

        SimpleCompositeNoAware(Converter<E> child) {
            this.child = child;
        }

//         @Override
//         public Converter<E> getChildConverter() {
//             return child;
//         }

//         @Override
//         public String transform(E event, String in) {
//             return in;
//         }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Composite converter that also counts {@code setContext} calls.
     */
//     private static class SimpleCompositeAware<E> extends CompositeConverter<E> {

        private int setContextCount = 0;

        private Context lastContext;

        private final Converter<E> child;

        SimpleCompositeAware(Converter<E> child) {
            this.child = child;
        }

//         @Override
//         public void setContext(Context context) {
//             setContextCount++;
//             lastContext = context;
//             super.setContext(context);
//         }

        public int getSetContextCount() {
            return setContextCount;
        }

        public Context getLastContext() {
            return lastContext;
        }

//         @Override
//         public Converter<E> getChildConverter() {
//             return child;
//         }

//         @Override
//         public String transform(E event, String in) {
//             return in;
//         }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Composite whose child throws on {@code setContext}.
     */
//     private static class CompositeWithFailingChild<E> extends CompositeConverter<E> {

        private final ContextAwareCountingConverter<E> child;

        CompositeWithFailingChild(ContextAwareCountingConverter<E> child) {
            this.child = child;
        }

//         @Override
//         public Converter<E> getChildConverter() {
//             return child;
//         }

//         @Override
//         public String transform(E event, String in) {
//             return in;
//         }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Converter whose {@code getNext()} throws.
     */
    private static class ConverterWithFailingNext<E> extends ContextAwareCountingConverter<E> {

        @Override
        public Converter<E> getNext() {
            throw new RuntimeException("getNext failed");
        }
    }

    /**
     * Composite with a {@code null} child but a non‑null next.
     */
//     private static class CompositeNullChildWithNext<E> extends CompositeConverter<E> {

        CompositeNullChildWithNext(Converter<E> next) {
            // initialise the next link using the method provided by the base class
//             setNext(next);
        }

//         @Override
//         public Converter<E> getChildConverter() {
//             return null;
//         }

//         @Override
//         public String transform(E event, String in) {
//             return in;
//         }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    /**
     * Composite that references itself as its child – used to provoke a
     * {@link StackOverflowError}.
     */
//     private static class SelfReferencingComposite<E> extends CompositeConverter<E> {

        private int setContextCount = 0;

        private Context lastContext;

//         @Override
//         public void setContext(Context context) {
//             setContextCount++;
//             lastContext = context;
//             super.setContext(context);
//         }

//         @Override
//         public Converter<E> getChildConverter() {
//             // self‑reference creates a cycle
//             return this;
//         }

//         @Override
//         public String transform(E event, String in) {
//             return in;
//         }

//         @Override
//         public String convert(E event) {
//             return null;
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
    }

    /**
     * Verify that the context is set on a simple chain consisting of a
     * {@link SimpleConverter}, a {@link SimpleCompositeConverter} (with a child),
     * and another {@link SimpleConverter} linked via {@code getNext()}.
     */
//     @Test
//     void shouldSetContextOnAllConvertersInChain() {
//         SimpleConverter<String> leaf = new SimpleConverter<>();
//         SimpleCompositeConverter<String> composite = new SimpleCompositeConverter<>(leaf);
//         SimpleConverter<String> head = new SimpleConverter<>();
//         head.setNext(composite);
//         ConverterUtil.setContextForConverters(context, head);
//         assertSame(context, head.getContext(), "Head converter should receive the context");
//         assertSame(context, composite.getContext(), "Composite converter should receive the context");
//         assertSame(context, leaf.getContext(), "Leaf (child) converter should receive the context");
//     }

    /**
     * Verify that passing {@code null} as the head does not throw an exception.
     */
    @Test
    void shouldHandleNullHeadGracefully() {
        assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(context, null));
    }

//     @Test
//     void shouldNotSetContextWhenConverterIsNeitherContextAwareNorComposite() {
//         SimpleNonAwareConverter<String> simple = new SimpleNonAwareConverter<>();
//         ConverterUtil.setContextForConverters(context, simple);
//         // No exception expected.
//     }

//     @Test
//     void shouldSetContextExactlyOnceOnSingleContextAwareConverter() {
//         ContextAwareCountingConverter<String> aware = new ContextAwareCountingConverter<>();
//         ConverterUtil.setContextForConverters(context, aware);
//         assertEquals(1, aware.getSetContextCount(), "setContext should be called once");
//         assertSame(context, aware.getLastContext(), "The supplied context must be stored");
//     }

//     @Test
//     void compositeWithoutContextAwareAndChildNotAware() {
//         SimpleNonAwareConverter<String> child = new SimpleNonAwareConverter<>();
//         SimpleCompositeNoAware<String> composite = new SimpleCompositeNoAware<>(child);
//         ConverterUtil.setContextForConverters(context, composite);
//         // No exception expected.
//     }

//     @Test
//     void compositeWithoutContextAware_childIsContextAware() {
//         ContextAwareCountingConverter<String> child = new ContextAwareCountingConverter<>();
//         SimpleCompositeNoAware<String> composite = new SimpleCompositeNoAware<>(child);
//         ConverterUtil.setContextForConverters(context, composite);
//         // composite itself is not a ContextAwareCountingConverter, so we cannot query it.
//         assertEquals(1, child.getSetContextCount(), "Child should receive setContext");
//         assertSame(context, child.getLastContext());
//     }

//     @Test
//     void compositeAwareWithAwareChild() {
//         ContextAwareCountingConverter<String> child = new ContextAwareCountingConverter<>();
//         SimpleCompositeAware<String> composite = new SimpleCompositeAware<>(child);
//         ConverterUtil.setContextForConverters(context, composite);
//         assertEquals(1, composite.getSetContextCount(), "Composite (ContextAware) should be called");
//         assertSame(context, composite.getLastContext());
//         assertEquals(1, child.getSetContextCount(), "Child (ContextAware) should be called");
//         assertSame(context, child.getLastContext());
//     }

//     @Test
//     void chainViaGetNext_MixedAwareness() {
//         ContextAwareCountingConverter<String> head = new ContextAwareCountingConverter<>();
//         SimpleNonAwareConverter<String> middle = new SimpleNonAwareConverter<>();
//         ContextAwareCountingConverter<String> tail = new ContextAwareCountingConverter<>();
//         head.setNext(middle);
//         middle.setNext(tail);
//         ConverterUtil.setContextForConverters(context, head);
//         assertEquals(1, head.getSetContextCount());
//         assertSame(context, head.getLastContext());
//         assertEquals(1, tail.getSetContextCount());
//         assertSame(context, tail.getLastContext());
//     }

//     @Test
//     void nestedCompositeRecursiveDepth() {
//         ContextAwareCountingConverter<String> deepest = new ContextAwareCountingConverter<>();
//         SimpleCompositeAware<String> inner = new SimpleCompositeAware<>(deepest);
//         SimpleCompositeAware<String> outer = new SimpleCompositeAware<>(inner);
//         ConverterUtil.setContextForConverters(context, outer);
//         assertEquals(1, outer.getSetContextCount());
//         assertSame(context, outer.getLastContext());
//         assertEquals(1, inner.getSetContextCount());
//         assertSame(context, inner.getLastContext());
//         assertEquals(1, deepest.getSetContextCount());
//         assertSame(context, deepest.getLastContext());
//     }

//     @Test
//     void nullContextIsPropagatedToContextAwareConverter() {
//         ContextAwareCountingConverter<String> aware = new ContextAwareCountingConverter<>();
//         ConverterUtil.setContextForConverters(null, aware);
//         assertEquals(1, aware.getSetContextCount());
//         assertNull(aware.getLastContext(), "Context should be null when supplied null");
//     }

//     @Test
//     void compositeWithNullChildDoesNotThrow() {
//         SimpleCompositeNoAware<String> composite = new SimpleCompositeNoAware<>(null);
//         assertDoesNotThrow(() -> ConverterUtil.setContextForConverters(context, composite));
//     }

//     @Test
//     void compositeChildHasItsOwnNextChain() {
//         ContextAwareCountingConverter<String> childAware = new ContextAwareCountingConverter<>();
//         ContextAwareCountingConverter<String> childNextAware = new ContextAwareCountingConverter<>();
//         childAware.setNext(childNextAware);
//         SimpleCompositeNoAware<String> composite = new SimpleCompositeNoAware<>(childAware);
//         ConverterUtil.setContextForConverters(context, composite);
//         assertEquals(1, childAware.getSetContextCount());
//         assertSame(context, childAware.getLastContext());
//         assertEquals(1, childNextAware.getSetContextCount());
//         assertSame(context, childNextAware.getLastContext());
//     }

//     @Test
//     void compositeFollowedByNextConverter() {
//         ContextAwareCountingConverter<String> child = new ContextAwareCountingConverter<>();
//         SimpleCompositeNoAware<String> composite = new SimpleCompositeNoAware<>(child);
//         ContextAwareCountingConverter<String> next = new ContextAwareCountingConverter<>();
//         composite.setNext(next);
//         ConverterUtil.setContextForConverters(context, composite);
//         assertEquals(1, child.getSetContextCount());
//         assertSame(context, child.getLastContext());
//         assertEquals(1, next.getSetContextCount());
//         assertSame(context, next.getLastContext());
//     }

//     @Test
//     void awareCompositeWithAwareChildAndNext() {
//         ContextAwareCountingConverter<String> child = new ContextAwareCountingConverter<>();
//         ContextAwareCountingConverter<String> next = new ContextAwareCountingConverter<>();
//         SimpleCompositeAware<String> composite = new SimpleCompositeAware<>(child);
//         composite.setNext(next);
//         ConverterUtil.setContextForConverters(context, composite);
//         assertEquals(1, composite.getSetContextCount());
//         assertSame(context, composite.getLastContext());
//         assertEquals(1, child.getSetContextCount());
//         assertSame(context, child.getLastContext());
//         assertEquals(1, next.getSetContextCount());
//         assertSame(context, next.getLastContext());
//     }

//     @Test
//     void compositeWithNullChildAndNonNullNext() {
//         ContextAwareCountingConverter<String> next = new ContextAwareCountingConverter<>();
//         CompositeNullChildWithNext<String> composite = new CompositeNullChildWithNext<>(next);
//         ConverterUtil.setContextForConverters(context, composite);
//         assertEquals(1, next.getSetContextCount());
//         assertSame(context, next.getLastContext());
//     }

//     @Test
//     void contextAwareConverterThrowsRuntimeException() {
//         ContextAware mockAware = mock(ContextAware.class);
//         doThrow(new RuntimeException("setContext failed")).when(mockAware).setContext(any());
//         // Create a mock Converter that also implements ContextAware via the extra interface.
//         Converter<String> mock = mock(Converter.class, withSettings().extraInterfaces(ContextAware.class));
//         when(mock.getNext()).thenReturn(null);
//         doThrow(new RuntimeException("setContext failed")).when((ContextAware) mock).setContext(any());
//         Executable exec = () -> ConverterUtil.setContextForConverters(context, mock);
//         RuntimeException ex = assertThrows(RuntimeException.class, exec);
//         assertEquals("setContext failed", ex.getMessage());
//     }

//     @Test
//     void converterGetNextThrowsRuntimeException() {
//         ConverterWithFailingNext<String> converter = new ConverterWithFailingNext<>();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.setContextForConverters(context, converter));
//         assertEquals("getNext failed", ex.getMessage());
//     }

//     @Test
//     void compositeChildSetContextThrowsRuntimeException() {
//         ContextAwareCountingConverter<String> failingChild = new ContextAwareCountingConverter<String>() {
// 
//             @Override
//             public void setContext(Context context) {
//                 throw new RuntimeException("child setContext failed");
//             }
//         };
//         CompositeWithFailingChild<String> composite = new CompositeWithFailingChild<>(failingChild);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.setContextForConverters(context, composite));
//         assertEquals("child setContext failed", ex.getMessage());
//     }

//     @Test
//     // safeguard against infinite loops
//     @Timeout(2)
//     void infiniteRecursionCausedByCyclicCompositeChildLeadsToStackOverflowError() {
//         SelfReferencingComposite<String> outer = new SelfReferencingComposite<>();
//         assertThrows(StackOverflowError.class, () -> ConverterUtil.setContextForConverters(context, outer));
//     }
}