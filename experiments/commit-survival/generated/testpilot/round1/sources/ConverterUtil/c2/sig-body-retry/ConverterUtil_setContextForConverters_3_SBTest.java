package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_SBTest {

    /**
     * Verifies that the supplied {@link Context} is set on every
     * {@link ContextAware} converter in the chain, including converters
     * nested inside a {@link CompositeConverter}.
     */
    @Test
    public void testSetContextForConverters() {
        // ----- arrange -------------------------------------------------------
        // mock Context
        Context mockContext = mock(Context.class);

        // head converter – implements ContextAware
        Converter<Object> head = mock(Converter.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));
        // make head.getNext() return the composite converter
        DummyCompositeConverter composite = new DummyCompositeConverter();
        when(head.getNext()).thenReturn(composite);

        // child of the composite – also implements ContextAware
        Converter<Object> child = mock(Converter.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));
        when(child.getNext()).thenReturn(null);
        composite.setChild(child);

        // next converter after head (to test the linear chain)
        Converter<Object> next = mock(Converter.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));
        when(next.getNext()).thenReturn(null);
        // link composite -> next
        when(composite.getNext()).thenReturn(next);

        // ----- act -----------------------------------------------------------
        ConverterUtil.setContextForConverters(mockContext, head);

        // ----- assert --------------------------------------------------------
        // head should have received the context
        verify(((ContextAware) head)).setContext(mockContext);
        // child (inside composite) should have received the context
        verify(((ContextAware) child)).setContext(mockContext);
        // next (linear chain) should have received the context
        verify(((ContextAware) next)).setContext(mockContext);
        // composite inherits ContextAwareBase, so its internal context field must be set
        assertEquals("CompositeConverter should have the supplied context",
                mockContext, composite.getContext());
    }

    /**
     * Minimal concrete {@link CompositeConverter} that allows us to set a child
     * converter and expose the protected {@code childConverter} field.
     */
    private static class DummyCompositeConverter extends CompositeConverter<Object> {
        // expose a setter for the protected field
        void setChild(Converter<Object> child) {
            this.childConverter = child;
        }

        // CompositeConverter requires an implementation of {@code transform}.
        // The signature in the version used by the tests is
        //   protected String transform(Object event, String in)
        @Override
        protected String transform(Object event, String in) {
            // No real transformation needed for the test.
            return null;
        }
    }
}
