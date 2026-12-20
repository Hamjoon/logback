package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.ModelFilter;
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
     * Verifies that {@code sealModelFilters} invokes {@code denyAll()} on the
     * phase‑one filter and {@code allowAll()} on the phase‑two filter of the
     * supplied {@link DefaultProcessor}.
     */
    @Test
    public void testSealModelFilters() {
        // Arrange -------------------------------------------------------------
        // Mock the two ModelFilter instances
        ModelFilter phaseOneFilter = Mockito.mock(ModelFilter.class);
        ModelFilter phaseTwoFilter = Mockito.mock(ModelFilter.class);

        // Mock the DefaultProcessor to return the above filters
        DefaultProcessor defaultProcessor = Mockito.mock(DefaultProcessor.class);
        Mockito.when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        Mockito.when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);

        // Mock a Context required by the abstract base class constructor
        Context context = Mockito.mock(Context.class);

        // Create a concrete subclass that exposes the protected method
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(context) {
            // expose the protected method for testing
            public void invokeSealModelFilters(DefaultProcessor dp) {
                sealModelFilters(dp);
            }
        };

        // Act -----------------------------------------------------------------
        linker.invokeSealModelFilters(defaultProcessor);

        // Assert --------------------------------------------------------------
        // Verify the expected interactions with the filters
        Mockito.verify(phaseOneFilter, Mockito.times(1)).denyAll();
        Mockito.verify(phaseTwoFilter, Mockito.times(1)).allowAll();

        // Ensure no other unexpected interactions occurred
        Mockito.verifyNoMoreInteractions(phaseOneFilter, phaseTwoFilter, defaultProcessor);
    }
}
