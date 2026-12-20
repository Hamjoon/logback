package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * A {@link DefaultProcessor} subclass that exposes the internal handler map
     * (named {@code handlerMap} in the Logback source) and provides test‑friendly
     * filters whose {@code denyAll()} / {@code allowAll()} calls can be observed.
     */
    private static class TestProcessor extends DefaultProcessor {

        /** flags set by the overridden filter methods */
        boolean phaseOneDenied = false;
        boolean phaseTwoAllowed = false;

        public TestProcessor() {
            // The real DefaultProcessor constructor requires a Context and a ModelInterpretationContext.
            // For the purpose of these tests we can safely pass {@code null} – the methods we use
            // (addHandler, getPhaseOneFilter, getPhaseTwoFilter) do not dereference them.
            super(null, null);
        }

        @Override
        public ChainedModelFilter getPhaseOneFilter() {
            return new ChainedModelFilter() {
                @Override
                public void denyAll() {
                    phaseOneDenied = true;
                }
            };
        }

        @Override
        public ChainedModelFilter getPhaseTwoFilter() {
            return new ChainedModelFilter() {
                @Override
                public void allowAll() {
                    phaseTwoAllowed = true;
                }
            };
        }

        /**
         * Retrieves the private {@code handlerMap} field from {@link DefaultProcessor}
         * using reflection. The map key is the model class, the value is the factory method.
         */
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> getHandlerMap() throws Exception {
            Field f = DefaultProcessor.class.getDeclaredField("handlerMap");
            f.setAccessible(true);
            return (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) f.get(this);
        }
    }

    /**
     * Verifies that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)}
     * registers a non‑null factory method for every model class that the linker is
     * supposed to handle.
     */
    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        // arrange
        Context dummyContext = null; // Context is not used by the code under test
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(dummyContext);
        TestProcessor processor = new TestProcessor();

        // act
        linker.link(processor);

        // assert – the internal map must contain an entry for each expected model class
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap = processor.getHandlerMap();
        assertNotNull("handler map should have been created", handlerMap);

        Class<? extends Model>[] expected = new Class[]{
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                SerializeModelModel.class,
                EventEvaluatorModel.class,
                ConversionRuleModel.class,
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

        for (Class<? extends Model> modelClass : expected) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " should be registered",
                    handlerMap.containsKey(modelClass));
            assertNotNull("Factory method for " + modelClass.getSimpleName() + " must not be null",
                    handlerMap.get(modelClass));
        }

        // calling link a second time must not change the map size (handlers are idempotent)
        int sizeBefore = handlerMap.size();
        linker.link(processor);
        assertEquals("Handler map size must stay constant after a second link() call",
                sizeBefore, processor.getHandlerMap().size());
    }

    /**
     * Checks that {@link ModelClassToModelHandlerLinkerBase#sealModelFilters(DefaultProcessor)}
     * invokes {@code denyAll()} on the first‑phase filter and {@code allowAll()} on the
     * second‑phase filter.
     */
    @Test
    public void testSealModelFiltersInvokesCorrectFilterMethods() {
        // arrange
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(null);
        TestProcessor processor = new TestProcessor();

        // pre‑condition: flags are false
        assertFalse(processor.phaseOneDenied);
        assertFalse(processor.phaseTwoAllowed);

        // act
        linker.sealModelFilters(processor);

        // assert
        assertTrue("Phase‑one filter should have been denied", processor.phaseOneDenied);
        assertTrue("Phase‑two filter should have been allowed", processor.phaseTwoAllowed);
    }

    /**
     * The {@code link} method does not guard against a {@code null} processor.
     * This test confirms that a {@link NullPointerException} is thrown, which is
     * the expected behaviour given the current implementation.
     */
    @Test(expected = NullPointerException.class)
    public void testLinkWithNullProcessorThrowsNPE() {
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(null);
        linker.link(null); // should throw NPE
    }

    /**
     * The {@code sealModelFilters} method also does not guard against a {@code null}
     * processor. Verify that it throws a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testSealModelFiltersWithNullProcessorThrowsNPE() {
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(null);
        linker.sealModelFilters(null); // should throw NPE
    }
}
