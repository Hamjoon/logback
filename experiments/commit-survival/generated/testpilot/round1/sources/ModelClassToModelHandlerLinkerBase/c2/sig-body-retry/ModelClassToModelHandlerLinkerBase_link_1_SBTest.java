package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class ModelClassToModelHandlerLinkerBase_link_1_SBTest {

    @Test
    public void testLink() {
        // Arrange: create a mock Context and a mock DefaultProcessor
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);

        // Act: invoke the link method
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(mockContext);
        linker.link(mockProcessor);

        // Assert: verify that a handler was added for each expected model class
        verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ShutdownHookModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SequenceNumberGeneratorModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SerializeModelModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(EventEvaluatorModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(DefineModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(IncludeModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ParamModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(PropertyModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(TimestampModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(StatusListenerModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ImplicitModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(IfModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ThenModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(ElseModel.class), any());
        verify(mockProcessor, times(1)).addHandler(eq(SiftModel.class), any());

        // Ensure no other interactions occurred
        verify(mockProcessor, times(16)).addHandler(any(), any());
        verifyNoMoreInteractions(mockProcessor);
    }
}
