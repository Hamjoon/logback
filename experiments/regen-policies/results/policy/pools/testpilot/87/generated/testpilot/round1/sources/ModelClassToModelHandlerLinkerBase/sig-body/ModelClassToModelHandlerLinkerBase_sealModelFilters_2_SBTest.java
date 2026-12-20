package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.filter.FilterAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sealModelFilters} method of
 * {@link ModelClassToModelHandlerLinkerBase}.
 */
public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected method for testing.
     */
    private static class TestLinker extends ModelClassToModelHandlerLinkerBase {
        @Override
        public void linkModelClassToHandler(Class<?> modelClass, Object handler) {
            // No‑op for the purpose of this test.
        }

        void callSealModelFilters(DefaultProcessor dp) {
            super.sealModelFilters(dp);
        }
    }

    @Test
    public void testSealModelFilters() {
        // Arrange
        TestLinker linker = new TestLinker();

        // Mock the DefaultProcessor and its two filter objects.
        DefaultProcessor defaultProcessor = Mockito.mock(DefaultProcessor.class);
        @SuppressWarnings("unchecked")
        FilterAttachableImpl<Object> phaseOneFilter = Mockito.mock(FilterAttachableImpl.class);
        @SuppressWarnings("unchecked")
        FilterAttachableImpl<Object> phaseTwoFilter = Mockito.mock(FilterAttachableImpl.class);

        Mockito.when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        Mockito.when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);

        // Act
        linker.callSealModelFilters(defaultProcessor);

        // Assert – verify that the correct filter methods were invoked exactly once.
        Mockito.verify(phaseOneFilter, Mockito.times(1)).denyAll();
        Mockito.verify(phaseTwoFilter, Mockito.times(1)).allowAll();

        // No other interactions should have occurred on the filters.
        Mockito.verifyNoMoreInteractions(phaseOneFilter, phaseTwoFilter);
    }
}
