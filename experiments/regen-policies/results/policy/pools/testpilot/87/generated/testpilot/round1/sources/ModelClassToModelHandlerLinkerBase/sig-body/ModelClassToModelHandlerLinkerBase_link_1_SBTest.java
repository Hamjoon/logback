package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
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
import ch.qos.logback.core.model.processor.ParamModelHandler;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.SiftModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelClassToModelHandlerLinkerBase_link_1_SBTest {

    @Test
    public void testLink() {
        // Arrange: a mock DefaultProcessor that records addHandler calls
        DefaultProcessor mockProcessor = mock(DefaultProcessor.class);

        // Act: invoke the link method on a concrete instance of the class under test
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase() {};
        linker.link(mockProcessor);

        // Assert: verify that a handler was added for each expected model class
        verify(mockProcessor).addHandler(eq(ImportModel.class), any());
        verify(mockProcessor).addHandler(eq(ShutdownHookModel.class), any());
        verify(mockProcessor).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(mockProcessor).addHandler(eq(SerializeModelModel.class), any());

        verify(mockProcessor).addHandler(eq(EventEvaluatorModel.class), any());
        verify(mockProcessor).addHandler(eq(ConversionRuleModel.class), any());

        verify(mockProcessor).addHandler(eq(DefineModel.class), any());
        verify(mockProcessor).addHandler(eq(IncludeModel.class), any());

        verify(mockProcessor).addHandler(eq(ParamModel.class), any());
        verify(mockProcessor).addHandler(eq(PropertyModel.class), any());
        verify(mockProcessor).addHandler(eq(TimestampModel.class), any());
        verify(mockProcessor).addHandler(eq(StatusListenerModel.class), any());
        verify(mockProcessor).addHandler(eq(ImplicitModel.class), any());

        verify(mockProcessor).addHandler(eq(IfModel.class), any());
        verify(mockProcessor).addHandler(eq(ThenModel.class), any());
        verify(mockProcessor).addHandler(eq(ElseModel.class), any());

        verify(mockProcessor).addHandler(eq(SiftModel.class), any());

        // Ensure no unexpected interactions occurred
        verifyNoMoreInteractions(mockProcessor);
    }
}
