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

/**
 * Tests that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers
 * a handler for every supported model class.
 */
public class ModelClassToModelHandlerLinkerBase_link_1_SBTest {

    @Test
    public void testLink() {
        // Arrange: a mock Context and a mock DefaultProcessor that records addHandler invocations
        Context context = Mockito.mock(Context.class);
        DefaultProcessor processor = Mockito.mock(DefaultProcessor.class);

        // Act: invoke the link method on a concrete (anonymous) instance
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(context) {};
        linker.link(processor);

        // Assert: verify that a handler was added for each expected model class
        Mockito.verify(processor).addHandler(ImportModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(ShutdownHookModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(SequenceNumberGeneratorModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(SerializeModelModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(EventEvaluatorModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(DefineModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(IncludeModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(ParamModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(PropertyModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(TimestampModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(StatusListenerModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(ImplicitModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(IfModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(ThenModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(ElseModel.class, Mockito.any());
        Mockito.verify(processor).addHandler(SiftModel.class, Mockito.any());

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(processor);
    }
}
