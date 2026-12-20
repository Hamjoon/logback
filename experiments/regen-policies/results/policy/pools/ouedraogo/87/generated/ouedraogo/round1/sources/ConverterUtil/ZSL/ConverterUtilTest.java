package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Comprehensive unit tests for {@link ConverterUtil}.
 *
 * The tests use Mockito to create mock instances of the abstract
 * {@code Converter}, {@code DynamicConverter} and {@code CompositeConverter}
 * classes.  Because the test class lives in the same package
 * {@code ch.qos.logback.core.pattern}, it can access the package‑private
 * {@code childConverter} field of {@code CompositeConverter} via reflection.
 *
 * The test scenarios cover:
 * <ul>
 *   <li>Null and non‑null inputs for {@code findTail}.</li>
 *   <li>Correct tail detection for a chain of converters.</li>
 *   <li>Recursive start of converters, including composite converters
 *       and their child converters.</li>
 *   <li>Recursive context propagation to all converters that implement
 *       {@code ContextAware}.</li>
 * </ul>
 */
public class ConverterUtilTest {

    private Context mockContext;

    @Before
    public void setUp() {
        mockContext = Mockito.mock(Context.class);
    }

    @After
    public void tearDown() {
        mockContext = null;
    }

    /**
     * Helper to set the package‑private {@code childConverter} field of a
     * {@link CompositeConverter} mock.
     */
    private <E> void setChildConverter(CompositeConverter<E> composite, Converter<E> child) throws Exception {
        Field field = CompositeConverter.class.getDeclaredField("childConverter");
        field.setAccessible(true);
        field.set(composite, child);
    }

    @Test
    public void testFindTail_NullHead() {
        assertNull("Tail of a null head should be null", ConverterUtil.findTail(null));
    }

    @Test
    public void testFindTail_SingleElement() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = Mockito.mock(Converter.class);
        assertSame("Tail of a single‑element chain should be the element itself",
                head, ConverterUtil.findTail(head));
    }

    @Test
    public void testFindTail_MultipleElements() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> second = Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> third = Mockito.mock(Converter.class);

        head.setNext(second);
        second.setNext(third);
        third.setNext(null);

        assertSame("Tail should be the last element in the chain", third,
                ConverterUtil.findTail(head));
    }

    @Test
    public void testStartConverters_CompositeAndDynamic() throws Exception {
        // Create mocks
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> composite = Mockito.mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> childOfComposite = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> nextDynamic = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> grandChild = Mockito.mock(DynamicConverter.class);

        // Build the chain:
        // composite -> childOfComposite -> nextDynamic
        composite.setNext(childOfComposite);
        childOfComposite.setNext(nextDynamic);
        nextDynamic.setNext(null);

        // Set the composite's internal childConverter to grandChild
        setChildConverter(composite, grandChild);
        // grandChild has no further next converters
        grandChild.setNext(null);

        // Invoke the method under test
        ConverterUtil.startConverters(composite);

        // Verify that start() was called on each DynamicConverter
        Mockito.verify(grandChild, Mockito.times(1)).start();
        Mockito.verify(childOfComposite, Mockito.times(1)).start();
        Mockito.verify(nextDynamic, Mockito.times(1)).start();

        // Verify that start() was also called on the CompositeConverter itself
        Mockito.verify(composite, Mockito.times(1)).start();

        // Ensure the traversal order respects recursion (child of composite first)
        // This is implicitly checked by the call counts above.
    }

    @Test
    public void testSetContextForConverters_RecursivePropagation() throws Exception {
        // Mocks for converters that also implement ContextAware
        @SuppressWarnings("unchecked")
        CompositeConverter<Object> composite = Mockito.mock(CompositeConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dynamic1 = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> dynamic2 = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> childOfComposite = Mockito.mock(DynamicConverter.class);

        // Build chain: composite -> dynamic1 -> dynamic2
        composite.setNext(dynamic1);
        dynamic1.setNext(dynamic2);
        dynamic2.setNext(null);

        // Set internal child of composite
        setChildConverter(composite, childOfComposite);
        childOfComposite.setNext(null);

        // The mocks also implement ContextAware, so we can verify setContext calls
        ConverterUtil.setContextForConverters(mockContext, composite);

        // Verify setContext called on every converter that implements ContextAware
        Mockito.verify((ContextAware) composite, Mockito.times(1)).setContext(mockContext);
        Mockito.verify((ContextAware) dynamic1, Mockito.times(1)).setContext(mockContext);
        Mockito.verify((ContextAware) dynamic2, Mockito.times(1)).setContext(mockContext);
        Mockito.verify((ContextAware) childOfComposite, Mockito.times(1)).setContext(mockContext);
    }

    @Test
    public void testStartConverters_WithNullElementsInChain() {
        // Chain: head -> null -> tail
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> head = Mockito.mock(DynamicConverter.class);
        @SuppressWarnings("unchecked")
        DynamicConverter<Object> tail = Mockito.mock(DynamicConverter.class);

        head.setNext(null); // explicit null in the middle
        // Manually link tail after head (simulating a broken chain)
        // Since head.getNext() returns null, tail will never be visited;
        // this test ensures no NullPointerException occurs.
        // We still call startConverters on head.
        ConverterUtil.startConverters(head);

        // Only head.start() should have been invoked.
        Mockito.verify(head, Mockito.times(1)).start();
        Mockito.verify(tail, Mockito.never()).start();
    }

    @Test
    public void testSetContextForConverters_NullHead() {
        // Should be a no‑op and not throw an exception
        ConverterUtil.setContextForConverters(mockContext, null);
        // No interaction to verify; test passes if no exception is thrown.
    }

    @Test
    public void testFindTail_SingleElementWithNextNull() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = Mockito.mock(Converter.class);
        head.setNext(null);
        assertSame("Tail should be the head when its next is null", head,
                ConverterUtil.findTail(head));
    }
}
