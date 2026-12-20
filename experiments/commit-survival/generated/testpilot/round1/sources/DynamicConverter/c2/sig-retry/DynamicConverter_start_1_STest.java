package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Test for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_STest {

    /**
     * A dummy converter that records whether {@code start()} was invoked and
     * whether a {@link Context} was injected.
     */
    public static class DummyConverter extends Converter<String> {
        boolean started = false;

        @Override
        public void start() {
            started = true;
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String convert(String event) {
            return null; // not used in this test
        }
    }

    /**
     * A concrete subclass of {@link DynamicConverter} that exposes the
     * protected members needed for the test.
     */
    public static class TestableDynamicConverter extends DynamicConverter<String> {

        /** expose the protected {@code setOptionList} as a public helper */
        public void setOptionList(List<String> options) {
            super.setOptionList(options);
        }

        /** expose the protected {@code converter} field */
        public Converter<String> getDelegate() {
            return this.converter;
        }

        @Override
        public String convert(String event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testStart() {
        // Mock a Context – we only need a non‑null instance.
        Context mockContext = Mockito.mock(Context.class);

        // Prepare the DynamicConverter with the fully‑qualified name of DummyConverter.
        TestableDynamicConverter dynConv = new TestableDynamicConverter();
        dynConv.setContext(mockContext);
        dynConv.setOptionList(Collections.singletonList(DummyConverter.class.getName()));

        // Invoke start().
        dynConv.start();

        // Verify that the DynamicConverter itself is started.
        assertTrue("DynamicConverter should be started", dynConv.isStarted());

        // Verify that a delegate converter was created.
        Converter<String> delegate = dynConv.getDelegate();
        assertNotNull("Delegate converter should not be null after start()", delegate);
        assertTrue("Delegate should be an instance of DummyConverter",
                delegate instanceof DummyConverter);

        DummyConverter dummy = (DummyConverter) delegate;

        // Verify that the delegate's start() method was called.
        assertTrue("DummyConverter.start() should have been invoked", dummy.started);

        // Verify that the delegate received the same Context.
        assertSame("DummyConverter should have received the same Context",
                mockContext, dummy.getContext());
    }
}
