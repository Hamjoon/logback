package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#setContext(Context)}.
 */
public class DynamicConverter_setContext_7_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code cab} field so that the test can
     * verify that {@code setContext} correctly delegates to it.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }

        ContextAwareBase getCab() {
            return this.cab;
        }
    }

    @Test
    public void testSetContext() {
        // Arrange: create a mock Context and the test converter instance.
        Context mockContext = Mockito.mock(Context.class);
        TestDynamicConverter converter = new TestDynamicConverter();

        // Act: invoke the method under test.
        converter.setContext(mockContext);

        // Assert: the internal ContextAwareBase should now hold the same Context.
        ContextAwareBase cab = converter.getCab();
        assertNotNull("ContextAwareBase should not be null", cab);
        assertSame("The context set on the converter must be stored in its ContextAwareBase",
                mockContext, cab.getContext());
    }
}
