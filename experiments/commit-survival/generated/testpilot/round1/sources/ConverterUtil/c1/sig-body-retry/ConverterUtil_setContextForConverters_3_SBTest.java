package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_SBTest {

    /**
     * Simple {@link Converter} that records the {@link Context} passed to {@code setContext}.
     */
    private static class TestConverter extends Converter<Object> {
        public Context receivedContext = null;

        // No @Override – the method is not declared directly in Converter in the
        // version used for the tests, but it is still invoked via reflection by
        // {@link ConverterUtil#setContextForConverters}. We simply capture the call.
        public void setContext(Context context) {
            this.receivedContext = context;
            // No need to delegate to super – the test only cares about the captured value.
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Simple {@link CompositeConverter} that records the {@link Context} passed to {@code setContext}
     * and allows a child converter to be supplied via constructor.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        public Context receivedContext = null;

        public TestCompositeConverter(Converter<Object> child) {
            // CompositeConverter defines a protected field named {@code childConverter}
            this.childConverter = child;
        }

        // Same reasoning as in {@link TestConverter}: we capture the call without
        // overriding a method that may not exist in the current API.
        public void setContext(Context context) {
            this.receivedContext = context;
        }

        @Override
        protected String transform(Object event, String in) {
            return in; // trivial implementation
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);

        // leaf converter that will be the child of the composite
        TestConverter child = new TestConverter();

        // composite converter with the child attached
        TestCompositeConverter composite = new TestCompositeConverter(child);

        // another converter linked via the "next" pointer of the composite
        TestConverter next = new TestConverter();
        composite.setNext(next);

        // Act
        ConverterUtil.setContextForConverters(mockContext, composite);

        // Assert – context must be set on the composite, its child, and the next converter
        assertSame("Composite should receive the context", mockContext, composite.receivedContext);
        assertSame("Child converter should receive the context", mockContext, child.receivedContext);
        assertSame("Next converter should receive the context", mockContext, next.receivedContext);
    }
}
