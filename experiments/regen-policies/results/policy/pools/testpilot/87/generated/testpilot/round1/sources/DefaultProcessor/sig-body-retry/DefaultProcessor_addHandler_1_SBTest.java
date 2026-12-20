package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultProcessor_addHandler_1_SBTest {

    /**
     * A {@link DefaultProcessor} subclass that forces the processing phase to {@code FIRST}
     * for any model class. This allows us to predict which filter will be touched
     * without relying on the internal phase‑determination logic.
     */
    static class TestProcessor extends DefaultProcessor {

        TestProcessor() {
            // DefaultProcessor requires a Context and a ModelInterpretationContext.
            super(Mockito.mock(Context.class), Mockito.mock(ModelInterpretationContext.class));
        }

        @Override
        protected ProcessingPhase determineProcessingPhase(Class<? extends Model> modelClass) {
            // Force the FIRST phase for the test model.
            return ProcessingPhase.FIRST;
        }
    }

    @Test
    public void testAddHandler() throws Exception {
        // Arrange ------------------------------------------------------------
        TestProcessor processor = new TestProcessor();

        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod factoryMethod = Mockito.mock(ModelHandlerFactoryMethod.class);

        // Act ----------------------------------------------------------------
        processor.addHandler(Model.class, factoryMethod);

        // Assert -------------------------------------------------------------
        // Verify that the internal map now contains the association we added.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        assertNotNull("Handler map should not be null", handlerMap);
        assertTrue("Handler map should contain the Model key",
                handlerMap.containsKey(Model.class));
        assertEquals("Handler map should associate Model with the supplied factory method",
                factoryMethod, handlerMap.get(Model.class));
    }
}
