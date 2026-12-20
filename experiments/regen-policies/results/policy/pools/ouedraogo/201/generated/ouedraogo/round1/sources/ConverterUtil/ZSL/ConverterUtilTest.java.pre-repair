package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.IdentityConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.color.HighlightingCompositeConverter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterUtilTest {

    /**
     * Helper to build a simple chain: head -> second -> third
     */
    private static class ChainBuilder {
        final Converter<Object> head;
        final Converter<Object> second;
        final Converter<Object> third;

        ChainBuilder() {
            head = new IdentityConverter<>();
            second = new LiteralConverter<>();
            third = new IdentityConverter<>();

            // link the chain
            head.setNext(second);
            second.setNext(third);
        }
    }

    @Test
    public void testFindTailWithMultipleElements() {
        ChainBuilder cb = new ChainBuilder();

        Converter<Object> tail = ConverterUtil.findTail(cb.head);
        // tail should be the third element
        assertThat(tail, is(cb.third));
        // ensure tail.getNext() is null
        assertNull(tail.getNext());
    }

    @Test
    public void testFindTailWithSingleElement() {
        IdentityConverter<Object> single = new IdentityConverter<>();
        Converter<Object> tail = ConverterUtil.findTail(single);
        assertThat(tail, is(single));
        assertNull(tail.getNext());
    }

    @Test
    public void testFindTailWithNullHead() {
        assertNull(ConverterUtil.findTail(null));
    }

    @Test
    public void testStartConvertersInvokesStartOnDynamicAndComposite() {
        // Build a composite converter with a child dynamic converter
        HighlightingCompositeConverter<Object> composite = new HighlightingCompositeConverter<>();
        IdentityConverter<Object> child = new IdentityConverter<>();

        // The composite holds its child in the protected field `childConverter`
        // Use reflection to inject the child (since the field is protected)
        try {
            java.lang.reflect.Field childField = CompositeConverter.class.getDeclaredField("childConverter");
            childField.setAccessible(true);
            childField.set(composite, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Spy on both converters to verify start() is called
        HighlightingCompositeConverter<Object> spyComposite = Mockito.spy(composite);
        IdentityConverter<Object> spyChild = Mockito.spy(child);

        // Re‑inject the spied child into the spied composite
        try {
            java.lang.reflect.Field childField = CompositeConverter.class.getDeclaredField("childConverter");
            childField.setAccessible(true);
            childField.set(spyComposite, spyChild);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Build a chain: spyComposite -> another dynamic converter
        LiteralConverter<Object> another = new LiteralConverter<>();
        LiteralConverter<Object> spyAnother = Mockito.spy(another);
        spyComposite.setNext(spyAnother);

        // Call the method under test
        ConverterUtil.startConverters(spyComposite);

        // Verify start() was invoked on the composite, its child, and the following converter
        Mockito.verify(spyComposite, Mockito.times(1)).start();
        Mockito.verify(spyChild, Mockito.times(1)).start();
        Mockito.verify(spyAnother, Mockito.times(1)).start();
    }

    @Test
    public void testSetContextForConvertersPropagatesToAllConvertersIncludingChildren() {
        ContextBase context = new ContextBase();
        context.setName("testContext");

        // Build a composite converter with a child dynamic converter
        HighlightingCompositeConverter<Object> composite = new HighlightingCompositeConverter<>();
        IdentityConverter<Object> child = new IdentityConverter<>();

        // Inject child via reflection
        try {
            java.lang.reflect.Field childField = CompositeConverter.class.getDeclaredField("childConverter");
            childField.setAccessible(true);
            childField.set(composite, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Build a chain: composite -> literalConverter
        LiteralConverter<Object> tail = new LiteralConverter<>();
        composite.setNext(tail);

        // Ensure none of them have a context yet
        assertNull(((ContextAware) composite).getContext());
        assertNull(((ContextAware) child).getContext());
        assertNull(((ContextAware) tail).getContext());

        // Apply context
        ConverterUtil.setContextForConverters(context, composite);

        // Verify each converter now holds the supplied context
        assertThat(((ContextAware) composite).getContext(), is(context));
        assertThat(((ContextAware) child).getContext(), is(context));
        assertThat(((ContextAware) tail).getContext(), is(context));
    }

    @Test
    public void testSetContextForConvertersHandlesNullHeadGracefully() {
        // Should not throw any exception
        ConverterUtil.setContextForConverters(new ContextBase(), null);
    }

    @Test
    public void testStartConvertersHandlesNullHeadGracefully() {
        // Should not throw any exception
        ConverterUtil.startConverters(null);
    }
}
