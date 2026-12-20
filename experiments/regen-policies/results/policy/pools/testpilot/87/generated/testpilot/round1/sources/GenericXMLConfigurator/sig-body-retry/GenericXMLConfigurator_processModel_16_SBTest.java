package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;   // <-- corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GenericXMLConfigurator_processModel_16_SBTest {

    /**
     * A thin subclass that disables the registration of model‑handler associations
     * (which are irrelevant for this unit test) while keeping the original
     * {@code processModel} implementation intact.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        TestConfigurator(Context ctx) {
            setContext(ctx);
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No‑op – we do not need any real handler associations for this test.
        }

        // GenericXMLConfigurator became abstract in newer Logback versions;
        // we satisfy the contract with a no‑op implementation.
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testProcessModel() throws JoranException {
        // ----- Arrange -------------------------------------------------------
        // Mock Context and its configuration lock
        Context mockContext = mock(Context.class);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        when(mockContext.getConfigurationLock()).thenReturn(mockLock);

        // Mock Model – no children, just a placeholder
        Model mockModel = mock(Model.class);

        // Mock ModelInterpretationContext and the nested SaxEventInterpretationContext
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        SaxEventInterpretationContext mockSaxCtx = mock(SaxEventInterpretationContext.class);
        when(mockMic.getInterpretationContext()).thenReturn(mockSaxCtx);
        when(mockSaxCtx.getContext()).thenReturn(mockContext);
        // The SaxEventInterpretationContext may ask for its own ModelInterpretationContext
        when(mockSaxCtx.getModelInterpretationContext()).thenReturn(mockMic);

        // Spy on the configurator to inject our mocked ModelInterpretationContext
        TestConfigurator configurator = new TestConfigurator(mockContext) {
            @Override
            protected void buildModelInterpretationContext() {
                // Directly assign the mocked MIC instead of building a real one
                this.modelInterpretationContext = mockMic;
            }
        };

        // ----- Act -----------------------------------------------------------
        configurator.processModel(mockModel);

        // ----- Assert --------------------------------------------------------
        // Verify that the lock was acquired and released exactly once
        verify(mockLock, times(1)).lock();
        verify(mockLock, times(1)).unlock();

        // Verify that the ModelInterpretationContext received the model and configurator hint
        verify(mockMic, times(1)).setTopModel(mockModel);
        verify(mockMic, times(1)).setConfiguratorHint(configurator);
    }
}
