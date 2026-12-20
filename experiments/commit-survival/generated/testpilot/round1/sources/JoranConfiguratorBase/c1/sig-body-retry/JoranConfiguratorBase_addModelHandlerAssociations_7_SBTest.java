package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Test that {@link JoranConfiguratorBase#addModelHandlerAssociations(DefaultProcessor)}
 * registers the expected model‑handler pairs.
 */
public class JoranConfiguratorBase_addModelHandlerAssociations_7_SBTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} so that we can
     * invoke the protected {@code addModelHandlerAssociations} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // No rules needed for this test – provide an empty implementation.
        // The @Override annotation is omitted to avoid signature mismatches
        // with different Logback versions.
        protected void addInstanceRules(RuleStore ruleStore) {
            // intentionally left blank
        }
    }

    @Test
    public void testAddModelHandlerAssociations() {
        // Arrange: a mock DefaultProcessor that records calls to addHandler(...)
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);
        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the protected method under test
        configurator.addModelHandlerAssociations(mockProcessor);

        // Assert: verify that addHandler was called once for each expected model class
        verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ShutdownHookModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(EventEvaluatorModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(DefineModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(IncludeModel.class), any());

        verify(mockProcessor, times(1)).addHandler(eq(ParamModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(PropertyModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(TimestampModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(StatusListenerModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ImplicitModel.class), any());

        verify(mockProcessor, times(1)).addHandler(eq(IfModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ThenModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ElseModel.class), any());

        verify(mockProcessor, times(1)).addHandler(eq(SiftModel.class), any());

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockProcessor);
    }
}
