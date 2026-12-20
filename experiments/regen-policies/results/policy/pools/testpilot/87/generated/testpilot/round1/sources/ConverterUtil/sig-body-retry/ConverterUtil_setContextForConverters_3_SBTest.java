package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_SBTest {

    @Test
    public void testSetContextForConverters() {
        // Mock Context that will be injected
        Context mockContext = Mockito.mock(Context.class);

        // Head converter – implements ContextAware
        TestContextAwareConverter head = new TestContextAwareConverter();

        // Child converter for the composite – also implements ContextAware
        TestContextAwareConverter child = new TestContextAwareConverter();

        // Composite converter that holds the child
        TestCompositeConverter composite = new TestCompositeConverter(child);

        // Link the chain: head -> composite -> plain (non‑ContextAware)
        head.setNext(composite);
        TestPlainConverter plain = new TestPlainConverter();
        composite.setNext(plain);

        // Invoke the method under test
        ConverterUtil.setContextForConverters(mockContext, head);

        // Verify that the Context was set on every ContextAware converter in the chain
        assertSame("Head converter should receive the context", mockContext, head.getContext());
        assertSame("Child converter (inside composite) should receive the context", mockContext, child.getContext());

        // The plain converter does not implement ContextAware – nothing to assert there,
        // the test simply ensures no exception was thrown and traversal continued.
    }

    /**
     * Simple Converter that also implements ContextAware so we can verify that
     * {@code setContext} is called.
     */
    static class TestContextAwareConverter extends Converter<String> implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // Minimal ContextAware implementation – no‑op for logging methods
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}

        // Required abstract method from Converter
        @Override
        public String convert(String event) {
            // No real conversion needed for the test
            return null;
        }
    }

    /**
     * CompositeConverter that allows us to inject a child converter.
     */
    static class TestCompositeConverter extends CompositeConverter<String> {
        TestCompositeConverter(Converter<String> child) {
            this.childConverter = child;
        }

        // Required abstract method from CompositeConverter
        @Override
        protected String transform(String event, String in) {
            // No real transformation needed for the test
            return null;
        }
    }

    /**
     * Plain Converter that does **not** implement ContextAware.
     */
    static class TestPlainConverter extends Converter<String> {
        // Required abstract method from Converter
        @Override
        public String convert(String event) {
            // No real conversion needed for the test
            return null;
        }
    }
}
