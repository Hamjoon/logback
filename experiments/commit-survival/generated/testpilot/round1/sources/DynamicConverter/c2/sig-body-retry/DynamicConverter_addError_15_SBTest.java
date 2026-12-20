package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link DynamicConverter#addError(String, Throwable)} correctly delegates
 * to its internal {@link ContextAwareBase} and registers an {@link ErrorStatus}
 * with the attached {@link Context}'s {@link StatusManager}.
 */
public class DynamicConverter_addError_15_SBTest {

    @Test
    public void testAddError() {
        // --------------------------------------------------------------------
        // Arrange: create a concrete DynamicConverter subclass so we can set a
        //          mock Context and later invoke addError.
        // --------------------------------------------------------------------
        class TestConverter extends DynamicConverter<Object> {
            // DynamicConverter is abstract – we must implement convert().
            @Override
            public String convert(Object event) {
                return null; // trivial implementation for the test
            }

            // expose the protected ContextAwareBase for potential introspection
            ContextAwareBase getCab() {
                return this.cab;
            }
        }

        TestConverter converter = new TestConverter();

        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mock Context to the converter (inherited from ContextAwareBase)
        converter.setContext(mockContext);

        // Define test inputs
        final String testMessage = "Test error message";
        final Throwable testThrowable = new RuntimeException("cause");

        // --------------------------------------------------------------------
        // Act: invoke the method under test
        // --------------------------------------------------------------------
        converter.addError(testMessage, testThrowable);

        // --------------------------------------------------------------------
        // Assert: verify that an ErrorStatus with the correct payload was added
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(status -> {
            // Must be an ErrorStatus
            if (!(status instanceof ErrorStatus)) {
                return false;
            }
            ErrorStatus es = (ErrorStatus) status;
            // Message and throwable must match the ones we supplied
            return testMessage.equals(es.getMessage()) && testThrowable == es.getThrowable();
        }));
    }
}
