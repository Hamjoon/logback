package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelClassToModelHandlerLinkerBase_link_1_SBTest {

    @Test
    public void testLink() {
        // Arrange: mock the processor that receives handler registrations
        DefaultProcessor processor = mock(DefaultProcessor.class);
        Context context = mock(Context.class);

        // Act: invoke the link method on a concrete instance of the abstract base class
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(context) {};
        linker.link(processor);

        // Assert: verify that a handler was added for each expected model class
        verify(processor).addHandler(eq(ImportModel.class), any());
        verify(processor).addHandler(eq(ShutdownHookModel.class), any());
        verify(processor).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(processor).addHandler(eq(SerializeModelModel.class), any());
        verify(processor).addHandler(eq(EventEvaluatorModel.class), any());
        verify(processor).addHandler(eq(ConversionRuleModel.class), any());
        verify(processor).addHandler(eq(DefineModel.class), any());
        verify(processor).addHandler(eq(IncludeModel.class), any());
        verify(processor).addHandler(eq(ParamModel.class), any());
        verify(processor).addHandler(eq(PropertyModel.class), any());
        verify(processor).addHandler(eq(TimestampModel.class), any());
        verify(processor).addHandler(eq(StatusListenerModel.class), any());
        verify(processor).addHandler(eq(ImplicitModel.class), any());
        verify(processor).addHandler(eq(IfModel.class), any());
        verify(processor).addHandler(eq(ThenModel.class), any());
        verify(processor).addHandler(eq(ElseModel.class), any());
        verify(processor).addHandler(eq(SiftModel.class), any());

        // No other interactions should have occurred
        verifyNoMoreInteractions(processor);
    }
}
