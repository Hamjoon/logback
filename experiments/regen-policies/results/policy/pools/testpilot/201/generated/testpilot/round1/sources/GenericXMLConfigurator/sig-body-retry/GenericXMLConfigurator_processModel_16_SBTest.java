package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_processModel_16_SBTest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator}
     * required for the test.  The only abstract method is {@code buildInterpretationContext},
     * which we implement by returning a new {@link ModelInterpretationContext}
     * constructed with the supplied {@link Model}.
     */
    private static class TestGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected ModelInterpretationContext buildInterpretationContext(Model model) {
            // The public constructor of ModelInterpretationContext accepts the top model.
            return new ModelInterpretationContext(model);
        }
    }

    @Test
    public void testProcessModel() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a mock Context that supplies a real ReentrantLock and a
        //           mock StatusManager (required by ContextAwareBase)
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ReentrantLock lock = new ReentrantLock();
        Mockito.when(mockContext.getConfigurationLock()).thenReturn(lock);
        // StatusManager is accessed only for logging; a mock is sufficient.
        ch.qos.logback.core.status.StatusManager mockStatusManager = Mockito.mock(ch.qos.logback.core.status.StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // -----------------------------------------------------------------
        // Arrange – the configurator under test (concrete subclass)
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new TestGenericXMLConfigurator();
        configurator.setContext(mockContext);

        // -----------------------------------------------------------------
        // Arrange – an (empty) Model instance
        // -----------------------------------------------------------------
        Model model = new Model();

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        configurator.processModel(model);

        // -----------------------------------------------------------------
        // Assert – inspect the private ModelInterpretationContext that
        //          GenericXMLConfigurator creates internally.
        // -----------------------------------------------------------------
        // 1. Retrieve the ModelInterpretationContext instance.
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object mic = micField.get(configurator);
        assertNotNull("ModelInterpretationContext should have been created", mic);

        // 2. Verify that the top model stored inside the context is the one we passed.
        Field topModelField = mic.getClass().getDeclaredField("topModel");
        topModelField.setAccessible(true);
        Model topModel = (Model) topModelField.get(mic);
        assertSame("Top model should be the model supplied to processModel()", model, topModel);

        // 3. Verify that the configurator hint stored inside the context points back to this configurator.
        Field hintField = mic.getClass().getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        Object hint = hintField.get(mic);
        assertSame("Configurator hint should be the configurator itself", configurator, hint);
    }
}
