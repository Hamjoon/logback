package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // common objects
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        Model parentModel = Mockito.mock(Model.class);

        // common stub for the ref and its substitution
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");
        // -----------------------------------------------------------------
        // Scenario 1: model stack is empty – depender should be the appenderRefModel itself
        // -----------------------------------------------------------------
        ModelInterpretationContext micEmpty = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micEmpty.isModelStackEmpty()).thenReturn(true);
        Mockito.when(micEmpty.subst("myAppender")).thenReturn("myAppenderSubstituted");

        analyser.handle(micEmpty, appenderRefModel);

        ArgumentCaptor<DependencyDefinition> captor1 = ArgumentCaptor.forClass(DependencyDefinition.class);
        Mockito.verify(micEmpty).addDependencyDefinition(captor1.capture());
        DependencyDefinition dd1 = captor1.getValue();

        assertSame("Depender should be the AppenderRefModel when stack is empty", appenderRefModel, dd1.getDepender());
        assertEquals("Reference should be the substituted value", "myAppenderSubstituted", dd1.getRef());

        // -----------------------------------------------------------------
        // Scenario 2: model stack is NOT empty – depender should be the parent model
        // -----------------------------------------------------------------
        ModelInterpretationContext micNonEmpty = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micNonEmpty.isModelStackEmpty()).thenReturn(false);
        Mockito.when(micNonEmpty.peekModel()).thenReturn(parentModel);
        Mockito.when(micNonEmpty.subst("myAppender")).thenReturn("myAppenderSubstituted");

        analyser.handle(micNonEmpty, appenderRefModel);

        ArgumentCaptor<DependencyDefinition> captor2 = ArgumentCaptor.forClass(DependencyDefinition.class);
        Mockito.verify(micNonEmpty).addDependencyDefinition(captor2.capture());
        DependencyDefinition dd2 = captor2.getValue();

        assertSame("Depender should be the parent model when stack is not empty", parentModel, dd2.getDepender());
        assertEquals("Reference should be the substituted value", "myAppenderSubstituted", dd2.getRef());
    }
}
