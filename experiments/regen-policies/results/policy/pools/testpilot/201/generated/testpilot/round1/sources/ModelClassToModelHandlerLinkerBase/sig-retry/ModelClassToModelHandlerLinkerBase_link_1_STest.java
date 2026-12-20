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
import ch.qos.logback.core.joran.spi.ModelHandlerFactoryMethod;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.Mockito;

/**
 * Tests that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers the expected
 * model‑handler pairs with the supplied {@link DefaultProcessor}.
 */
public class ModelClassToModelHandlerLinkerBase_link_1_STest {

    @Test
    public void testLink() {
        // Arrange: a mock DefaultProcessor that will record calls to addHandler(...)
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);
        Context mockContext = mock(Context.class);

        // The class under test – instantiate with a (mock) Context.
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(mockContext) {};

        // Act: perform the linking
        linker.link(mockProcessor);

        // Assert: verify that a representative subset of model‑handler pairs were registered.
        verify(mockProcessor).addHandler(eq(IfModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(ThenModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(ElseModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());

        verify(mockProcessor).addHandler(eq(SiftModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());

        verify(mockProcessor).addHandler(eq(ImportModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(ShutdownHookModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(SequenceNumberGeneratorModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(SerializeModelModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(EventEvaluatorModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(ConversionRuleModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(DefineModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(IncludeModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(PropertyModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(TimestampModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(StatusListenerModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());
        verify(mockProcessor).addHandler(eq(ImplicitModel.class), Mockito.<ModelHandlerFactoryMethod<?>>any());

        // Ensure no other unexpected interactions occurred.
        verifyNoMoreInteractions(mockProcessor);
    }
}
