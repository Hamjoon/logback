package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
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
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandler;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_addModelHandlerAssociations_7_SBTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} so that we can
     * instantiate it and invoke the protected {@code addModelHandlerAssociations}
     * method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no‑op for this test
        }

        @Override
        protected void addImplicitRules(RuleStore ruleStore) {
            // no‑op for this test
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange: create configurator and a mock DefaultProcessor
        TestConfigurator configurator = new TestConfigurator();
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);

        // Act: invoke the protected method via reflection
        Method method = JoranConfiguratorBase.class
                .getDeclaredMethod("addModelHandlerAssociations", DefaultProcessor.class);
        method.setAccessible(true);
        method.invoke(configurator, mockProcessor);

        // Assert: verify that addHandler was called for each expected model class
        Class<?>[] expectedModelClasses = new Class<?>[]{
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                EventEvaluatorModel.class,
                DefineModel.class,
                IncludeModel.class,
                ParamModel.class,
                PropertyModel.class,
                TimestampModel.class,
                StatusListenerModel.class,
                ImplicitModel.class,
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                SiftModel.class
        };

        for (Class<?> modelClass : expectedModelClasses) {
            verify(mockProcessor).addHandler(eq(modelClass), any(ModelHandler.class));
        }

        // No other interactions should have taken place
        verifyNoMoreInteractions(mockProcessor);
    }
}
