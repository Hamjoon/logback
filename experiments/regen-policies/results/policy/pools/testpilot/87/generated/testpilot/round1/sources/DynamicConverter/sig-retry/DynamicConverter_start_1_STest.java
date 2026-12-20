package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_STest {

    /**
     * A simple converter used to verify that {@code DynamicConverter#start()}
     * correctly instantiates the converter, injects the context and starts it
     * when it implements {@link LifeCycle}.
     */
    public static class TestConverter implements ContextAware, LifeCycle {

        Context context;
        boolean contextSet = false;
        boolean started = false;
        boolean stopped = false;

        // ---------- ContextAware ----------
        @Override
        public void setContext(Context context) {
            this.context = context;
            this.contextSet = true;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        // ---------- LifeCycle ----------
        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.stopped = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Prepare a Logback context
        Context context = new ContextBase();

        // Create a concrete instance of the abstract DynamicConverter.
        // The only abstract method to implement is convert(Object).
        DynamicConverter dynamicConverter = new DynamicConverter() {
            @Override
            public String convert(Object event) {
                // Conversion is irrelevant for this test.
                return null;
            }
        };
        dynamicConverter.setContext(context);

        // Use reflection to inject the TestConverter class into the private field
        java.lang.reflect.Field converterClassField = DynamicConverter.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(dynamicConverter, TestConverter.class);

        // Invoke the method under test
        dynamicConverter.start();

        // Verify that the internal converter was created
        java.lang.reflect.Field converterField = DynamicConverter.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        Object internalConverter = converterField.get(dynamicConverter);
        assertNotNull("Converter should have been instantiated", internalConverter);
        assertTrue("Converter should be an instance of TestConverter",
                internalConverter instanceof TestConverter);

        TestConverter testConverter = (TestConverter) internalConverter;

        // Verify that the context was injected
        assertTrue("Context should have been set on the converter", testConverter.contextSet);
        assertSame("Injected context should be the same as the one set on DynamicConverter",
                context, testConverter.context);

        // Verify that the converter's start() method was called
        assertTrue("Converter's start() should have been invoked", testConverter.started);

        // Verify that DynamicConverter itself reports being started
        assertTrue("DynamicConverter should be started after start()", dynamicConverter.isStarted());
    }
}
