package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DefaultProcessor#getPhaseTwoFilter()}.
 *
 * The test verifies that the {@code getPhaseTwoFilter()} method returns the exact
 * instance stored in the private {@code phaseTwoFilter} field. Because the
 * field is package‑private and has no public setter, the test uses reflection
 * to inject a mock filter and then asserts that the getter returns that same
 * mock.
 */
public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the constructor arguments required by DefaultProcessor
        Context contextMock = Mockito.mock(Context.class);
        ModelInterpretationContext micMock = Mockito.mock(ModelInterpretationContext.class);

        // Create the processor instance using the mocked dependencies
        DefaultProcessor processor = new DefaultProcessor(contextMock, micMock);

        // Access the private 'phaseTwoFilter' field via reflection
        Field phaseTwoField = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        phaseTwoField.setAccessible(true);

        // Determine the concrete type of the field (it is an inner class)
        Class<?> filterClass = phaseTwoField.getType();

        // Create a mock of that exact type
        Object mockFilter = Mockito.mock(filterClass);

        // Inject the mock into the processor instance
        phaseTwoField.set(processor, mockFilter);

        // ----- act -----------------------------------------------------------
        // Retrieve the filter through the public getter
        Object returnedFilter = processor.getPhaseTwoFilter();

        // ----- assert ---------------------------------------------------------
        // The getter must return the same instance that was injected
        assertSame("The getter should return the exact instance stored in the field",
                mockFilter, returnedFilter);
    }
}
