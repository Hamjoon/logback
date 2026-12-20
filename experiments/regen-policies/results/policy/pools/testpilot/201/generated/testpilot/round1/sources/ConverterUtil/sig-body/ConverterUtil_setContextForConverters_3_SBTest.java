package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_SBTest {

    /**
     * Verifies that the context is set on every converter in the chain,
     * including converters that are children of a {@link CompositeConverter}.
     */
    @Test
    public void testSetContextForConverters() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Context and a small converter chain:
        // head (CompositeConverter) -> leaf (simple Converter)
        // The CompositeConverter has its own child (also a simple Converter).
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // leaf converter (no children)
        SimpleConverter leaf = new SimpleConverter();

        // child of the composite converter
        SimpleConverter compositeChild = new SimpleConverter();

        // composite converter that holds the child
        SimpleCompositeConverter composite = new SimpleCompositeConverter(compositeChild);
        // link the composite's next to the leaf, forming a linear chain
        composite.setNext(leaf);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        ConverterUtil.setContextForConverters(mockContext, composite);

        // -----------------------------------------------------------------
        // Assert – each converter that participates in the chain must have
        // received the same Context instance.
        // -----------------------------------------------------------------
        assertSame("Composite converter should receive the context",
                mockContext, composite.getContext());
        assertSame("Composite's child should receive the context",
                mockContext, compositeChild.getContext());
        assertSame("Leaf converter should receive the context",
                mockContext, leaf.getContext());
    }

    // -----------------------------------------------------------------
    // Helper classes – minimal concrete implementations required for the test.
    // -----------------------------------------------------------------

    /**
     * Minimal concrete {@link Converter} that stores the next converter
     * and inherits {@link ContextAwareBase} behaviour.
     */
    private static class SimpleConverter extends Converter<String> {
        @Override
        protected String convert(String event) {
            return "";
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    /**
     * Minimal concrete {@link CompositeConverter} that exposes a constructor
     * to set its {@code childConverter} field.
     */
    private static class SimpleCompositeConverter extends CompositeConverter<String> {
        SimpleCompositeConverter(Converter<String> child) {
            this.childConverter = child; // protected field from CompositeConverter
        }

        @Override
        protected String transform(String event, String in) {
            return in; // trivial implementation
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }
}
