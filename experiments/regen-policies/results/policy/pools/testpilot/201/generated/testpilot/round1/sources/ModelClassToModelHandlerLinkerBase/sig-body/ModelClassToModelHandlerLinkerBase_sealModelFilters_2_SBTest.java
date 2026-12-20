package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests the protected {@code sealModelFilters} method of {@link ModelClassToModelHandlerLinkerBase}.
 */
public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_SBTest {

    @Test
    public void testSealModelFilters() throws Exception {
        // Arrange: create mocks for the phase filters and the DefaultProcessor
        @SuppressWarnings("unchecked")
        Filter<Object> phaseOneFilter = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> phaseTwoFilter = Mockito.mock(Filter.class);

        DefaultProcessor defaultProcessor = Mockito.mock(DefaultProcessor.class);
        Mockito.when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        Mockito.when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);

        // Instance of the class under test (concrete, no abstract members)
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase();

        // Act: invoke the protected method via reflection
        java.lang.reflect.Method sealMethod = ModelClassToModelHandlerLinkerBase.class
                .getDeclaredMethod("sealModelFilters", DefaultProcessor.class);
        sealMethod.setAccessible(true);
        sealMethod.invoke(linker, defaultProcessor);

        // Assert: verify that the correct filter methods were called exactly once
        verify(phaseOneFilter, times(1)).denyAll();
        verify(phaseTwoFilter, times(1)).allowAll();
        verifyNoMoreInteractions(phaseOneFilter, phaseTwoFilter);
    }
}
