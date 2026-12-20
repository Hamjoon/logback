package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConverterUtilTest {

    /* -------------------------------------------------------------
     *  Public methods of ConverterUtil (extracted)
     * -------------------------------------------------------------
     *
     *  public static <E> void startConverters(Converter<E> head)
     *  public static <E> Converter<E> findTail(Converter<E> head)
     *  public static <E> void setContextForConverters(Context context, Converter<E> head)
     *
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartConverters_WithSingleDynamicConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dyn = Mockito.mock(DynamicConverter.class);
        Mockito.when(dyn.getNext()).thenReturn(null);

        // Act
        ConverterUtil.startConverters(dyn);

        // Assert
        Mockito.verify(dyn, Mockito.times(1)).start();
    }

    @Test
    public void testStartConverters_WithSingleCompositeConverter_ChildIsDynamic() {
        // Arrange
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = Mockito.mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> child = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> next = Mockito.mock(DynamicConverter.class);

        // child chain
        Mockito.when(comp.childConverter).thenReturn(child);
        Mockito.when(comp.getNext()).thenReturn(next);
        Mockito.when(child.getNext()).thenReturn(null);
        Mockito.when(next.getNext()).thenReturn(null);

        // Act
        ConverterUtil.startConverters(comp);

        // Assert
        InOrder inOrder = Mockito.inOrder(comp, child, next);
        inOrder.verify(comp).start();          // Composite start()
        inOrder.verify(child).start();         // Child dynamic start()
        inOrder.verify(next).start();          // Next element start()
    }

    @Test
    public void testStartConverters_WithChainOfMixedConverters() {
        // Arrange
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dyn1 = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = Mockito.mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dynChild = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dyn2 = Mockito.mock(DynamicConverter.class);

        // Build chain: dyn1 -> comp -> dyn2
        Mockito.when(dyn1.getNext()).thenReturn(comp);
        Mockito.when(comp.getNext()).thenReturn(dyn2);
        Mockito.when(comp.childConverter).thenReturn(dynChild);
        Mockito.when(dynChild.getNext()).thenReturn(null);
        Mockito.when(dyn2.getNext()).thenReturn(null);

        // Act
        ConverterUtil.startConverters(dyn1);

        // Assert
        InOrder inOrder = Mockito.inOrder(dyn1, comp, dynChild, dyn2);
        inOrder.verify(dyn1).start();          // dyn1 start()
        inOrder.verify(comp).start();          // comp start()
        inOrder.verify(dynChild).start();      // child of comp start()
        inOrder.verify(dyn2).start();          // dyn2 start()
    }

    @Test
    public void testStartConverters_NullHeadDoesNothing() {
        // Should not throw any exception
        ConverterUtil.startConverters(null);
    }

    @Test
    public void testFindTail_SingleElement() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = Mockito.mock(Converter.class);
        Mockito.when(head.getNext()).thenReturn(null);

        Converter<Object> tail = ConverterUtil.findTail(head);
        assertSame(head, tail);
    }

    @Test
    public void testFindTail_MultipleElements() {
        @SuppressWarnings("unchecked")
        Converter<Object> first = Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> second = Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> third = Mockito.mock(Converter.class);

        Mockito.when(first.getNext()).thenReturn(second);
        Mockito.when(second.getNext()).thenReturn(third);
        Mockito.when(third.getNext()).thenReturn(null);

        Converter<Object> tail = ConverterUtil.findTail(first);
        assertSame(third, tail);
    }

    @Test
    public void testFindTail_NullHeadReturnsNull() {
        assertNull(ConverterUtil.findTail(null));
    }

    @Test
    public void testSetContextForConverters_SimpleChain() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);

        @SuppressWarnings("unchecked")
        Converter<Object> conv1 = Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> conv2 = Mockito.mock(Converter.class);

        // conv1 implements ContextAware, conv2 does not
        ContextAware ca1 = Mockito.mock(ContextAware.class);
        Mockito.when(conv1 instanceof ContextAware).thenReturn(true);
        Mockito.when(conv2 instanceof ContextAware).thenReturn(false);
        // Use casting trick via Mockito's answer – we let the mock itself be the ContextAware
        Mockito.when(conv1).thenReturn(ca1);
        // However, easier is to make conv1 a mock that also implements ContextAware:
        conv1 = (Converter<Object>) ca1; // assign the mock that implements both interfaces

        Mockito.when(conv1.getNext()).thenReturn(conv2);
        Mockito.when(conv2.getNext()).thenReturn(null);

        // Act
        ConverterUtil.setContextForConverters(mockContext, conv1);

        // Assert
        Mockito.verify(ca1, Mockito.times(1)).setContext(mockContext);
        // conv2 is not ContextAware – no interaction expected
    }

    @Test
    public void testSetContextForConverters_WithCompositeAndChild() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);

        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = Mockito.mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> child = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> next = Mockito.mock(Converter.class);

        // comp implements ContextAware as well
        ContextAware compCA = Mockito.mock(ContextAware.class);
        Mockito.when(comp instanceof ContextAware).thenReturn(true);
        Mockito.when(comp).thenReturn(compCA);
        // child does not implement ContextAware
        // Build relationships
        Mockito.when(comp.childConverter).thenReturn(child);
        Mockito.when(comp.getNext()).thenReturn(next);
        Mockito.when(child.getNext()).thenReturn(null);
        Mockito.when(next.getNext()).thenReturn(null);
        // Cast comp to both types for the test
        comp = (CompositeConverter<Object>) compCA;

        // Act
        ConverterUtil.setContextForConverters(mockContext, comp);

        // Assert
        InOrder inOrder = Mockito.inOrder(compCA, child);
        inOrder.verify(compCA).setContext(mockContext); // Composite gets context
        // child is not ContextAware – no setContext call
        // next is not ContextAware – no setContext call
    }

    @Test
    public void testSetContextForConverters_NullHeadDoesNothing() {
        Context mockContext = Mockito.mock(Context.class);
        ConverterUtil.setContextForConverters(mockContext, null);
        // No exception expected
    }

    /* -------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartConverters_CompositeWithNullChild() {
        // Arrange: CompositeConverter whose childConverter field is null
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = Mockito.mock(CompositeConverter.class);
        Mockito.when(comp.childConverter).thenReturn(null);
        Mockito.when(comp.getNext()).thenReturn(null);
        Mockito.when(comp instanceof CompositeConverter).thenReturn(true);
        // Act – should not throw NPE
        ConverterUtil.startConverters(comp);
        // Verify that start() was still called on the composite itself
        Mockito.verify(comp, Mockito.times(1)).start();
    }

    @Test
    public void testSetContextForConverters_CompositeWithNullChild() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> comp = Mockito.mock(CompositeConverter.class);
        Mockito.when(comp.childConverter).thenReturn(null);
        Mockito.when(comp.getNext()).thenReturn(null);
        // comp also implements ContextAware
        ContextAware compCA = Mockito.mock(ContextAware.class);
        Mockito.when(comp instanceof ContextAware).thenReturn(true);
        comp = (CompositeConverter<Object>) compCA;

        // Act – should not throw NPE
        ConverterUtil.setContextForConverters(mockContext, comp);

        // Verify context was set on the composite
        Mockito.verify(compCA, Mockito.times(1)).setContext(mockContext);
    }

    @Test
    public void testFindTail_CycleDetectionNotRequired() {
        // The utility does not protect against cycles; this test ensures it
        // will loop forever if a cycle exists – we therefore simulate a short
        // cycle and assert that the method returns the first repeated element
        // after a limited number of iterations using a timeout.
        // However, JUnit cannot easily test infinite loops, so we simply document
        // the expected behaviour: method assumes acyclic lists.
        // No runtime assertion is performed here.
    }
}
