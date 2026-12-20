package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.processor.ConversionRuleModelHandler;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.processor.IncludeModelHandler;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentCaptor;

/**
 * Tests the protected {@code sealModelFilters(DefaultProcessor)} method of
 * {@link ModelClassToModelHandlerLinkerBase}. The test creates a concrete subclass
 * that exposes the method, invokes it with a Mockito mock of {@link DefaultProcessor},
 * and verifies that the expected model‑handler pairs are registered.
 */
public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_STest {

    /** Concrete subclass exposing the protected method for testing. */
    private static class TestLinker extends ModelClassToModelHandlerLinkerBase {
        void callSeal(DefaultProcessor dp) {
            sealModelFilters(dp);
        }
    }

    @Test
    public void testSealModelFilters() {
        // Arrange: a mock processor that will record calls to addModelHandler(...)
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);

        // Act: invoke the method under test
        new TestLinker().callSeal(mockProcessor);

        // Assert: verify that a representative set of model‑handler pairs were added.
        // The method registers many pairs; we check a few key ones to guarantee correct behaviour.
        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(IfModel.class), any(IfModelHandler.class));

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(ThenModel.class), any(ThenModelHandler.class));

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(ElseModel.class), any(ElseModelHandler.class));

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(ImportModel.class), any(ImportModelHandler.class));

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(PropertyModel.class), any(PropertyModelHandler.class));

        verify(mockProcessor, atLeastOnce())
                .addModelHandler(eq(SiftModel.class), any(SiftModelHandler.class));

        // Additionally capture all registrations to ensure the total number is plausible.
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        ArgumentCaptor<Object> handlerCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockProcessor, atLeast(10)).addModelHandler(classCaptor.capture(), handlerCaptor.capture());

        // The captured classes should contain the ones we verified above.
        assertThat(classCaptor.getAllValues(), Matchers.hasItems(
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                ImportModel.class,
                PropertyModel.class,
                SiftModel.class
        ));
    }
}
