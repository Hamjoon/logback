package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_STest {

    /**
     * Verifies that {@code DynamicConverter.start()} correctly marks the converter as started
     * when a non‑null {@link Context} is supplied.
     */
    @Test
    public void testStart() {
        // Arrange – create a concrete subclass of the abstract DynamicConverter
        class TestConverter extends DynamicConverter<Object> {
            @Override
            public String convert(Object event) {
                return "";
            }
        }

        // Mock a Context (the real implementation is not needed for this test)
        Context mockContext = mock(Context.class);

        // Instantiate the converter and inject the mocked context
        TestConverter converter = new TestConverter();
        converter.setContext(mockContext);

        // Pre‑condition: the converter must not be started yet
        assertFalse("Converter should be stopped before start()", ((LifeCycle) converter).isStarted());

        // Act – invoke the method under test
        converter.start();

        // Assert – the converter reports that it is started
        assertTrue("Converter should be started after start()", ((LifeCycle) converter).isStarted());

        // Verify that no interaction with the context was required for a successful start
        // (i.e., start() does not call any methods on the context in the happy path)
        verifyNoMoreInteractions(mockContext);
    }
}
