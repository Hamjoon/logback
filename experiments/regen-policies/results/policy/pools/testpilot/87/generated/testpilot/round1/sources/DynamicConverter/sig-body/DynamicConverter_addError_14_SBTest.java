package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;

/**
 * Tests for {@link DynamicConverter#addError(String)}.
 */
public class DynamicConverter_addError_14_SBTest {

    /**
     * Verifies that {@code DynamicConverter.addError(String)} delegates the call
     * to its internal {@link ContextAwareBase} instance.
     */
    @Test
    public void testAddError() {
        // Arrange: create a concrete converter and inject a mocked ContextAwareBase.
        TestDynamicConverter converter = new TestDynamicConverter();
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);
        converter.setCab(mockCab);

        // Act: invoke the method under test.
        String errorMessage = "sample error message";
        converter.addError(errorMessage);

        // Assert: the mock should have received exactly one call with the same message.
        Mockito.verify(mockCab, times(1)).addError(errorMessage);
    }

    /**
     * Minimal concrete implementation of {@link DynamicConverter} that exposes
     * a setter for the protected {@code cab} field so that it can be replaced
     * with a mock during testing.
     *
     * @param <E> the type of the event object (unused in this test)
     */
    private static class TestDynamicConverter<E> extends DynamicConverter<E> {
        /** Allows the test to inject a mock {@link ContextAwareBase}. */
        void setCab(ContextAwareBase cab) {
            this.cab = cab;
        }

        @Override
        public String convert(E event) {
            // No conversion logic needed for this test.
            return null;
        }
    }
}
