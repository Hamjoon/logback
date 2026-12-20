package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConverterUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public methods (listed in the class comment).</li>
 *   <li>Typical/normal use cases for each method.</li>
 *   <li>Edge‑case and exception scenarios (null arguments, empty chains, composite recursion).</li>
 *   <li>Verification that the correct lifecycle methods are invoked on the various converter types.</li>
 * </ul>
 */
public class ConverterUtilTest {

    /* ---------------------------------------------------------------------- */
    /* Helper utilities                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * Sets the {@code childConverter} field of a {@link CompositeConverter}
     * via reflection.  The field in Logback is package‑private, therefore we
     * can access it without breaking encapsulation for test purposes.
     */
    private static void setChildConverter(CompositeConverter<?> composite,
                                           Converter<?> child) {
        try {
            java.lang.reflect.Field f = CompositeConverter.class.getDeclaredField("childConverter");
            f.setAccessible(true);
            f.set(composite, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Tests for {@code findTail(...)}                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFindTail_SingleNode() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenReturn(null);

        Converter<Object> tail = ConverterUtil.findTail(head);
        assertSame("Tail of a single‑node chain must be the node itself", head, tail);
    }

    @Test
    public void testFindTail_MultiNode() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> middle = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> tail = mock(Converter.class);

        when(head.getNext()).thenReturn(middle);
        when(middle.getNext()).thenReturn(tail);
        when(tail.getNext()).thenReturn(null);

        Converter<Object> result = ConverterUtil.findTail(head);
        assertSame("Tail should be the last node in the chain", tail, result);
    }

    @Test
    public void testFindTail_NullHead() {
        Converter<Object> tail = ConverterUtil.findTail(null);
        assertNull("Tail of a null head must be null", tail);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Tests for {@code startConverters(...)}                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartConverters_DynamicOnly() {
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dc1 = mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dc2 = mock(DynamicConverter.class);

        // chain: dc1 -> dc2
        when(dc1.getNext()).thenReturn(dc2);
        when(dc2.getNext()).thenReturn(null);

        ConverterUtil.startConverters(dc1);

        // verify start() called on both dynamic converters in order
        InOrder inOrder = inOrder(dc1, dc2);
        inOrder.verify(dc1).start();
        inOrder.verify(dc2).start();
        verifyNoMoreInteractions(dc1, dc2);
    }

    @Test
    public void testStartConverters_WithCompositeRecursiveChild() {
        // Create a composite converter that has its own child chain
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> childDyn = mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> sibling = mock(DynamicConverter.class);

        // Set up the composite's child chain (childDyn -> null)
        setChildConverter(comp, childDyn);
        when(childDyn.getNext()).thenReturn(null);
        when(childDyn.start()).thenCallRealMethod(); // just to allow verification

        // The main chain: comp -> sibling
        when(comp.getNext()).thenReturn(sibling);
        when(sibling.getNext()).thenReturn(null);

        // start() is defined in DynamicConverter, but CompositeConverter also
        // implements start() (in Logback it inherits from DynamicConverter via
        // CompositeConverter extends DynamicConverter). For the mock we stub it.
        doNothing().when(comp).start();

        ConverterUtil.startConverters(comp);

        // Expected order:
        // 1. recurse into childDyn (start)
        // 2. start the composite itself
        // 3. start sibling
        InOrder order = inOrder(childDyn, comp, sibling);
        order.verify(childDyn).start();
        order.verify(comp).start();
        order.verify(sibling).start();
    }

    @Test
    public void testStartConverters_NullHead() {
        // Should simply do nothing and not throw.
        ConverterUtil.startConverters(null);
        // No assertions – the test passes if no exception is thrown.
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Tests for {@code setContextForConverters(...)}                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetContextForConverters_SimpleChain() {
        Context ctx = mock(Context.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c1 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c2 = mock(Converter.class);

        // make both converters implement ContextAware via a mock subclass
        ContextAware ca1 = mock(ContextAware.class);
        ContextAware ca2 = mock(ContextAware.class);

        // Wire the mocks together: c1 -> c2 -> null
        when(c1.getNext()).thenReturn(c2);
        when(c2.getNext()).thenReturn(null);

        // Since the real Converter class does not implement ContextAware,
        // we need to make the mock return true for instanceof checks.
        // Mockito does this automatically when the mock class implements the interface.
        // Therefore we create the mocks as implements ContextAware.
        Converter<Object> caMock1 = (Converter<Object>) ca1;
        Converter<Object> caMock2 = (Converter<Object>) ca2;

        // Override the previous stubbing to use the ContextAware mocks
        when(caMock1.getNext()).thenReturn(caMock2);
        when(caMock2.getNext()).thenReturn(null);

        ConverterUtil.setContextForConverters(ctx, caMock1);

        verify(ca1).setContext(ctx);
        verify(ca2).setContext(ctx);
    }

    @Test
    public void testSetContextForConverters_WithCompositeRecursive() {
        Context ctx = mock(Context.class);
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> child = mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> sibling = mock(DynamicConverter.class);

        // comp implements ContextAware as well
        ContextAware compAware = (ContextAware) comp;

        // Set child converter of composite
        setChildConverter(comp, child);
        when(child.getNext()).thenReturn(null); // child chain ends

        // Main chain: comp -> sibling
        when(comp.getNext()).thenReturn(sibling);
        when(sibling.getNext()).thenReturn(null);

        // sibling also implements ContextAware
        ContextAware siblingAware = (ContextAware) sibling;

        // Execute
        ConverterUtil.setContextForConverters(ctx, comp);

        // Verify context set on composite, its child, and sibling
        verify(compAware).setContext(ctx);
        verify(((ContextAware) child)).setContext(ctx);
        verify(siblingAware).setContext(ctx);
    }

    @Test
    public void testSetContextForConverters_NullHead() {
        Context ctx = mock(Context.class);
        // Should be a no‑op and not throw.
        ConverterUtil.setContextForConverters(ctx, null);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Summary of public methods (for documentation / sanity)             */
    /* ---------------------------------------------------------------------- */

    /**
     * The public API of {@link ConverterUtil} that is exercised by this test
     * suite:
     *
     * <pre>
     * public static <E> void startConverters(Converter<E> head)
     * public static <E> Converter<E> findTail(Converter<E> head)
     * public static <E> void setContextForConverters(Context context, Converter<E> head)
     * </pre>
     *
     * The tests above cover normal operation, null arguments, empty chains,
     * recursive composite handling and verification of lifecycle method calls.
     */
}
