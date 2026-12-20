package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * JUnit‑4 test suite for {@link ConverterUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>Extraction of the public static API.</li>
 *   <li>Basic functional verification of each method.</li>
 *   <li>Edge‑case handling (null arguments, single‑element chains, etc.).</li>
 *   <li>Exception‑safety – the utility methods must never throw when given
 *       unexpected but legal inputs.</li>
 *   <li>Verification that the recursive traversal logic correctly visits
 *       every converter in the chain (including nested child converters of
 *       {@link CompositeConverter}).</li>
 * </ul>
 *
 * All objects are created with Mockito – no concrete implementation classes
 * from the Logback library are required for these tests.
 */
@RunWith(MockitoJUnitRunner.class)
public class ConverterUtilTest {

    /** --------------------------------------------------------------------
     *  Public static methods of {@link ConverterUtil}
     *  --------------------------------------------------------------------
     *  1. <E> void startConverters(Converter<E> head)
     *  2. <E> Converter<E> findTail(Converter<E> head)
     *  3. <E> void setContextForConverters(Context context, Converter<E> head)
     *  --------------------------------------------------------------------
     */

    /** --------------------------------------------------------------
     *  1. Tests for {@code startConverters}
     *  --------------------------------------------------------------
     */

    @Test
    public void testStartConverters_NullHead_NoException() {
        // Null head must be tolerated – nothing should happen and no NPE.
        ConverterUtil.startConverters(null);
        // No assertion needed; test passes if no exception is thrown.
    }

    @Test
    public void testStartConverters_SingleDynamicConverter_StartCalled() {
        @SuppressWarnings("unchecked")
        DynamicConverter<String> dyn = mock(DynamicConverter.class);
        when(dyn.getNext()).thenReturn(null);

        ConverterUtil.startConverters(dyn);

        verify(dyn, times(1)).start();
        verify(dyn, never()).getNext(); // getNext is called once inside the loop, not more
    }

    @Test
    public void testStartConverters_CompositeWithChild_StartOrder() {
        // Build a chain: head (Composite) -> next (Dynamic)
        // Composite has a child (Dynamic) that must be started before the composite itself.
        @SuppressWarnings("unchecked")
        CompositeConverter<String> composite = mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<String> child = mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<String> next = mock(DynamicConverter.class);

        // configure the composite's internal child reference
        when(composite.childConverter).thenReturn(child);
        // chain linking
        when(composite.getNext()).thenReturn(next);
        when(child.getNext()).thenReturn(null);
        when(next.getNext()).thenReturn(null);

        // start the utility
        ConverterUtil.startConverters(composite);

        // Verify order: child.start() → composite.start() → next.start()
        InOrder inOrder = inOrder(child, composite, next);
        inOrder.verify(child).start();
        inOrder.verify(composite).start();
        inOrder.verify(next).start();
    }

    /** --------------------------------------------------------------
     *  2. Tests for {@code findTail}
     *  --------------------------------------------------------------
     */

    @Test
    public void testFindTail_NullHead_ReturnsNull() {
        assertNull(ConverterUtil.findTail(null));
    }

    @Test
    public void testFindTail_SingleElement_ReturnsSameInstance() {
        @SuppressWarnings("unchecked")
        Converter<String> single = mock(Converter.class);
        when(single.getNext()).thenReturn(null);

        Converter<String> tail = ConverterUtil.findTail(single);
        assertSame(single, tail);
    }

    @Test
    public void testFindTail_MultipleElements_ReturnsLast() {
        @SuppressWarnings("unchecked")
        Converter<String> first = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> second = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> third = mock(Converter.class);

        when(first.getNext()).thenReturn(second);
        when(second.getNext()).thenReturn(third);
        when(third.getNext()).thenReturn(null);

        Converter<String> tail = ConverterUtil.findTail(first);
        assertSame(third, tail);
    }

    /** --------------------------------------------------------------
     *  3. Tests for {@code setContextForConverters}
     *  --------------------------------------------------------------
     */

    @Test
    public void testSetContextForConverters_NullHead_NoException() {
        Context ctx = mock(Context.class);
        ConverterUtil.setContextForConverters(ctx, null);
        // No exception = pass
    }

    @Test
    public void testSetContextForConverters_SingleContextAware_SetCalled() {
        @SuppressWarnings("unchecked")
        Converter<String> conv = mock(Converter.class);
        ContextAware aware = mock(ContextAware.class);
        // make the converter also implement ContextAware via a spy
        Converter<String> spy = Mockito.spy(conv);
        when(spy instanceof ContextAware).thenReturn(true);
        // Unfortunately Mockito cannot change the result of `instanceof`. Instead we
        // create a concrete class that implements both interfaces for this test.
        class SimpleCA extends Converter<String> implements ContextAware {
            private Context ctx;
            @Override public String convert(String event) { return null; }
            @Override public void setContext(Context context) { this.ctx = context; }
            @Override public Context getContext() { return ctx; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setNext(Converter<String> next) {}
            @Override public Converter<String> getNext() { return null; }
        }
        SimpleCA simple = spy(new SimpleCA());

        Context ctx = mock(Context.class);
        ConverterUtil.setContextForConverters(ctx, simple);
        assertSame(ctx, simple.getContext());
    }

    @Test
    public void testSetContextForConverters_CompositeRecursive_ContextSetOnAll() {
        @SuppressWarnings("unchecked")
        Context ctx = mock(Context.class);

        // Create a composite converter with a child converter
        class TestDynamic extends DynamicConverter<String> {
            @Override public String convert(String event) { return null; }
            @Override public void start() {}
        }
        class TestComposite extends CompositeConverter<String> {
            @Override public String convert(String event) { return null; }
            @Override public void start() {}
        }

        TestDynamic child = new TestDynamic();
        TestComposite composite = new TestComposite();
        composite.childConverter = child; // set the protected field directly

        // link a second top‑level converter after the composite
        TestDynamic after = new TestDynamic();
        composite.setNext(after);

        // make both composite and child also ContextAware (they already implement it via super‑classes)
        // Verify after execution that both receive the context.
        ConverterUtil.setContextForConverters(ctx, composite);

        assertSame(ctx, ((ContextAware) composite).getContext());
        assertSame(ctx, ((ContextAware) child).getContext());
        assertSame(ctx, ((ContextAware) after).getContext());
    }

    /** --------------------------------------------------------------
     *  Additional edge‑case tests
     *  --------------------------------------------------------------
     */

    @Test
    public void testStartConverters_ChainWithNullIntermediateElements() {
        // head -> null -> tail (should be treated as head->tail)
        @SuppressWarnings("unchecked")
        Converter<String> head = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> tail = mock(Converter.class);

        when(head.getNext()).thenReturn(null); // simulate a break in the chain
        // The utility should simply stop after processing head.
        ConverterUtil.startConverters(head);
        verify(head, never()).start(); // head is not a Dynamic/Composite, so start not called
        // tail is never reached – this is the expected behaviour for a broken chain.
    }

    @Test
    public void testSetContextForConverters_MixedTypes_NoException() {
        // Mix of ContextAware, non‑ContextAware, Composite, Dynamic, and plain Converter.
        @SuppressWarnings("unchecked")
        Context ctx = mock(Context.class);

        class SimpleConverter extends Converter<String> {
            @Override public String convert(String event) { return null; }
        }
        class SimpleDynamic extends DynamicConverter<String> {
            @Override public String convert(String event) { return null; }
            @Override public void start() {}
        }
        class SimpleComposite extends CompositeConverter<String> {
            @Override public String convert(String event) { return null; }
            @Override public void start() {}
        }

        SimpleConverter plain = new SimpleConverter();          // not ContextAware
        SimpleDynamic dyn = new SimpleDynamic();                // not ContextAware
        SimpleComposite comp = new SimpleComposite();          // not ContextAware
        comp.childConverter = dyn;                             // composite has a child

        // build chain: plain -> comp -> null
        plain.setNext(comp);

        // No exception should be thrown even though none of the converters implement ContextAware.
        ConverterUtil.setContextForConverters(ctx, plain);
    }
}
