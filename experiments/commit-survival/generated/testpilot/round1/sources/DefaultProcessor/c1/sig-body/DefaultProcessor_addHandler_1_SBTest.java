package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)}.
 */
public class DefaultProcessor_addHandler_1_SBTest {

    // simple dummy model classes
    public static class DummyModelFirst extends NamedComponentModel { }
    public static class DummyModelSecond extends NamedComponentModel { }

    @Test
    public void testAddHandler() throws Exception {
        // -----------------------------------------------------------------
        // Mocks for the factory method and the two phase filters
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod factoryMock = Mockito.mock(ModelHandlerFactoryMethod.class);

        @SuppressWarnings("unchecked")
        DefaultProcessor.ModelClassFilter phaseOneFilterMock =
                Mockito.mock(DefaultProcessor.ModelClassFilter.class);
        @SuppressWarnings("unchecked")
        DefaultProcessor.ModelClassFilter phaseTwoFilterMock =
                Mockito.mock(DefaultProcessor.ModelClassFilter.class);

        // -----------------------------------------------------------------
        // A map that tells the processor which processing phase to use for
        // each dummy model class.
        // -----------------------------------------------------------------
        Map<Class<? extends Model>, DefaultProcessor.ProcessingPhase> phaseMap = new HashMap<>();
        phaseMap.put(DummyModelFirst.class, DefaultProcessor.ProcessingPhase.FIRST);
        phaseMap.put(DummyModelSecond.class, DefaultProcessor.ProcessingPhase.SECOND);

        // -----------------------------------------------------------------
        // Create a concrete processor that returns our mocked filters and
        // uses the above phase map.
        // -----------------------------------------------------------------
        DefaultProcessor processor = new DefaultProcessor() {
            @Override
            protected DefaultProcessor.ProcessingPhase determineProcessingPhase(
                    Class<? extends Model> modelClass) {
                return phaseMap.get(modelClass);
            }

            @Override
            protected ModelClassFilter getPhaseOneFilter() {
                return phaseOneFilterMock;
            }

            @Override
            protected ModelClassFilter getPhaseTwoFilter() {
                return phaseTwoFilterMock;
            }
        };

        // -----------------------------------------------------------------
        // Invoke the method under test for both dummy model classes
        // -----------------------------------------------------------------
        processor.addHandler(DummyModelFirst.class, factoryMock);
        processor.addHandler(DummyModelSecond.class, factoryMock);

        // -----------------------------------------------------------------
        // Verify that the correct filter received the allow() call
        // -----------------------------------------------------------------
        Mockito.verify(phaseOneFilterMock, Mockito.times(1))
                .allow(DummyModelFirst.class);
        Mockito.verify(phaseTwoFilterMock, Mockito.times(1))
                .allow(DummyModelSecond.class);

        // -----------------------------------------------------------------
        // Verify that the internal map now contains the two entries
        // -----------------------------------------------------------------
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> internalMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        assertThat(internalMap.keySet(), Matchers.containsInAnyOrder(
                DummyModelFirst.class, DummyModelSecond.class));
        assertSame(factoryMock, internalMap.get(DummyModelFirst.class));
        assertSame(factoryMock, internalMap.get(DummyModelSecond.class));
    }
}
