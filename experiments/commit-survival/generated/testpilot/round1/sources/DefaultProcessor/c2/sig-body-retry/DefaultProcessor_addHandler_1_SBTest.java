package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultProcessor_addHandler_1_SBTest {

    // -------------------------------------------------------------------------
    // Dummy model classes used for the test
    // -------------------------------------------------------------------------
    public static class FirstModel extends Model { }
    public static class SecondModel extends Model { }

    /**
     * A thin subclass of {@link DefaultProcessor} that lets us control the
     * processing phase returned by {@code determineProcessingPhase}. The
     * original method is package‑private in the Logback source, so we can
     * override it here.
     */
    private static class TestProcessor extends DefaultProcessor {
        private final ProcessingPhase forcedPhase;

        TestProcessor(Context context,
                     ModelInterpretationContext mic,
                     ProcessingPhase forcedPhase) {
            super(context, mic);
            this.forcedPhase = forcedPhase;
        }

        @Override
        ProcessingPhase determineProcessingPhase(Class<? extends Model> modelClass) {
            // Ignore the model class – always return the phase we were constructed with.
            return forcedPhase;
        }
    }

    @Test
    public void testAddHandler() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify handling for the FIRST processing phase
        // -----------------------------------------------------------------
        ModelHandlerFactoryMethod factoryFirst = Mockito.mock(ModelHandlerFactoryMethod.class);
        Context contextFirst = Mockito.mock(Context.class);
        ModelInterpretationContext micFirst = Mockito.mock(ModelInterpretationContext.class);
        TestProcessor processorFirst = new TestProcessor(contextFirst, micFirst, ProcessingPhase.FIRST);

        // invoke the method under test
        processorFirst.addHandler(FirstModel.class, factoryFirst);

        // use reflection to obtain the private map that stores the handlers
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> mapFirst =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processorFirst);

        // the map must contain exactly one entry linking FirstModel to the mock factory
        assertEquals("Map should contain exactly one entry after first addHandler", 1, mapFirst.size());
        assertTrue("Map must contain the FirstModel key", mapFirst.containsKey(FirstModel.class));
        assertSame("Factory stored in map must be the mock we passed", factoryFirst, mapFirst.get(FirstModel.class));

        // -----------------------------------------------------------------
        // 2. Verify handling for the SECOND processing phase
        // -----------------------------------------------------------------
        ModelHandlerFactoryMethod factorySecond = Mockito.mock(ModelHandlerFactoryMethod.class);
        Context contextSecond = Mockito.mock(Context.class);
        ModelInterpretationContext micSecond = Mockito.mock(ModelInterpretationContext.class);
        TestProcessor processorSecond = new TestProcessor(contextSecond, micSecond, ProcessingPhase.SECOND);

        processorSecond.addHandler(SecondModel.class, factorySecond);

        Field mapField2 = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
        mapField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> mapSecond =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField2.get(processorSecond);

        // the map must contain exactly one entry linking SecondModel to the mock factory
        assertEquals("Map should contain exactly one entry after second addHandler", 1, mapSecond.size());
        assertTrue("Map must contain the SecondModel key", mapSecond.containsKey(SecondModel.class));
        assertSame("Factory stored in map must be the mock we passed", factorySecond, mapSecond.get(SecondModel.class));
    }
}
