package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Fixed test for {@link DynamicConverter#addStatus(Status)}.
 * The original test failed because {@code DynamicConverter} is abstract and
 * requires an implementation of {@code convert(Object)}.  A minimal concrete
 * subclass is provided for the test.
 */
public class DynamicConverter_addStatus_9_SBTest {

    /** Minimal concrete implementation of {@link DynamicConverter}. */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new TestConverter();
        converter.setContext(mockContext);

        // Mock a Status instance
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the Status was delegated to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(mockStatus);
    }
}
