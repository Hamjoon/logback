package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it and invoke {@link DynamicConverter#start()}.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testStart() {
        // Create the concrete converter and verify it is not started initially.
        TestConverter converter = new TestConverter();
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Mock a Context and inject it into the converter.
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);

        // Invoke the method under test.
        converter.start();

        // Verify that the converter reports itself as started.
        assertTrue("Converter should be started after start() is called with a context", converter.isStarted());

        // Verify that the injected context is the one returned by getContext().
        assertSame("The context returned by getContext() should be the one we set", mockContext, converter.getContext());

        // Additionally, ensure that the converter implements LifeCycle and that the
        // started flag is consistent with LifeCycle's contract.
        assertTrue("Converter should be an instance of LifeCycle and report started", ((LifeCycle) converter).isStarted());
    }
}
