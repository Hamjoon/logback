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

/**
 * Tests that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers the expected
 * model‑handler pairs with the supplied {@link DefaultProcessor}.
 */
public class ModelClassToModelHandlerLinkerBase_link_1_STest {

    @Test
    public void testLink() {
        // Arrange: a mock DefaultProcessor that will record calls to addHandler(...)
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);

        // The class under test – we can instantiate it directly because it has no abstract members.
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase() {};

        // Act: perform the linking
        linker.link(mockProcessor);

        // Assert: verify that a representative subset of model‑handler pairs were registered.
        // (We test a few key mappings; the rest are exercised indirectly by the same code path.)
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(IfModel.class), Mockito.any(IfModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(ThenModel.class), Mockito.any(ThenModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(ElseModel.class), Mockito.any(ElseModelHandler.class));

        Mockito.verify(mockProcessor).addHandler(Mockito.eq(SiftModel.class), Mockito.any(SiftModelHandler.class));

        Mockito.verify(mockProcessor).addHandler(Mockito.eq(ImportModel.class), Mockito.any(ImportModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(ShutdownHookModel.class), Mockito.any(ShutdownHookModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(SequenceNumberGeneratorModel.class), Mockito.any(SequenceNumberGeneratorModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(SerializeModelModel.class), Mockito.any(SerializeModelModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(EventEvaluatorModel.class), Mockito.any(EventEvaluatorModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(ConversionRuleModel.class), Mockito.any(ConversionRuleModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(DefineModel.class), Mockito.any(DefineModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(IncludeModel.class), Mockito.any(IncludeModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(PropertyModel.class), Mockito.any(PropertyModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(TimestampModel.class), Mockito.any(TimestampModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(StatusListenerModel.class), Mockito.any(StatusListenerModelHandler.class));
        Mockito.verify(mockProcessor).addHandler(Mockito.eq(ImplicitModel.class), Mockito.any(ImplicitModelHandler.class));

        // Ensure no other unexpected interactions occurred.
        Mockito.verifyNoMoreInteractions(mockProcessor);
    }
}
