package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code sealModelFilters} method of
 * {@link ModelClassToModelHandlerLinkerBase}.
 */
public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_SBTest {

    /**
     * Concrete subclass that exposes the protected method for testing.
     */
    private static class TestLinker extends ModelClassToModelHandlerLinkerBase {
        void callSealModelFilters(DefaultProcessor defaultProcessor) {
            sealModelFilters(defaultProcessor);
        }
    }

    @Test
    public void testSealModelFilters() {
        // Arrange – create mocks for DefaultProcessor and its two filters
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        DefaultProcessor.Filter phaseOneFilter = mock(DefaultProcessor.Filter.class);
        DefaultProcessor.Filter phaseTwoFilter = mock(DefaultProcessor.Filter.class);

        when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);

        TestLinker linker = new TestLinker();

        // Act – invoke the method under test
        linker.callSealModelFilters(defaultProcessor);

        // Assert – verify that the correct filter methods were called exactly once
        verify(phaseOneFilter, times(1)).denyAll();
        verify(phaseTwoFilter, times(1)).allowAll();

        // No other interactions should have occurred
        verifyNoMoreInteractions(phaseOneFilter, phaseTwoFilter, defaultProcessor);
    }
}
