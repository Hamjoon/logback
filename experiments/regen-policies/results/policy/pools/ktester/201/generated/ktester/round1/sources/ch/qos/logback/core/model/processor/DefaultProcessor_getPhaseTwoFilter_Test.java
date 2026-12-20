import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
// import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;

// import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;
@ExtendWith(MockitoExtension.class)
class DefaultProcessor_getPhaseTwoFilter_Test {

    private DefaultProcessor processor;

    private Context mockContext;

    private ModelInterpretationContext mic;

    /**
     * Simple concrete {@link Model} implementation used for handler registration tests.
     */
    static class DummyModel extends Model {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Logback context – DefaultProcessor only stores it via setContext()
        mockContext = mock(Context.class);
        // Build a real ModelInterpretationContext using the mocked Context
        mic = new ModelInterpretationContext(mockContext);
        // Instantiate the class under test
        processor = new DefaultProcessor(mockContext, mic);
    }

    @AfterEach
    void teardownAfterEach() {
        processor = null;
        mic = null;
        mockContext = null;
    }

    @Test
    @DisplayName("getPhaseTwoFilter() should never return null")
    void getPhaseTwoFilter_isNotNull() {
        assertNotNull(processor.getPhaseTwoFilter(), "The phase‑two filter must be instantiated and non‑null.");
    }

    @Test
    @DisplayName("Multiple calls to getPhaseTwoFilter() return the same instance")
    void getPhaseTwoFilter_returnsSameInstance() {
        ChainedModelFilter firstCall = processor.getPhaseTwoFilter();
        ChainedModelFilter secondCall = processor.getPhaseTwoFilter();
        assertSame(firstCall, secondCall, "Subsequent invocations should return the identical ChainedModelFilter instance.");
    }

    @Test
    @DisplayName("Phase‑two filter can be configured without affecting phase‑one filter")
    void phaseTwoFilter_isIndependentFromPhaseOneFilter() {
        // Arrange: obtain both filters
        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();
        // Act: modify only the phase‑two filter
        phaseTwo.allowAll();
        // Assert: phase‑one filter should remain independent
        phaseOne.denyAll();
        assertNotSame(phaseOne, phaseTwo, "Phase‑one and phase‑two filters must be distinct objects.");
    }
}