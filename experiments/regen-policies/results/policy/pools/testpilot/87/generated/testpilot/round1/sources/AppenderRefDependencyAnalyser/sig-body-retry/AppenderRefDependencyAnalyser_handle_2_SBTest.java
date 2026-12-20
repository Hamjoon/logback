package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // 1) mic.isModelStackEmpty() == true  → depender should be the AppenderRefModel itself
        // -----------------------------------------------------------------
        ModelInterpretationContext micEmpty = Mockito.mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");
        Mockito.when(micEmpty.subst("myAppender")).thenReturn("myAppenderSubstituted");
        Mockito.when(micEmpty.isModelStackEmpty()).thenReturn(true);

        // AppenderRefDependencyAnalyser now requires a Context in its constructor
        Context mockContext = Mockito.mock(Context.class);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(mockContext);
        analyser.handle(micEmpty, appenderRefModel);

        ArgumentCaptor<DependencyDefinition> captorEmpty = ArgumentCaptor.forClass(DependencyDefinition.class);
        Mockito.verify(micEmpty).addDependencyDefinition(captorEmpty.capture());
        DependencyDefinition ddEmpty = captorEmpty.getValue();

        // Verify that the depender is the appenderRefModel itself
        Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
        dependerField.setAccessible(true);
        Object dependerEmpty = dependerField.get(ddEmpty);
        assertSame("When the model stack is empty, the depender must be the AppenderRefModel",
                appenderRefModel, dependerEmpty);

        // Verify that the reference has been substituted
        Field refField = DependencyDefinition.class.getDeclaredField("reference");
        refField.setAccessible(true);
        Object referenceEmpty = refField.get(ddEmpty);
        assertEquals("Reference must be the substituted value", "myAppenderSubstituted", referenceEmpty);

        // -----------------------------------------------------------------
        // 2) mic.isModelStackEmpty() == false → depender should be the model on top of the stack
        // -----------------------------------------------------------------
        ModelInterpretationContext micNonEmpty = Mockito.mock(ModelInterpretationContext.class);
        Model parentModel = Mockito.mock(Model.class);
        // reuse the same appenderRefModel mock – its behaviour is already defined
        Mockito.when(micNonEmpty.subst("myAppender")).thenReturn("myAppenderSubstituted");
        Mockito.when(micNonEmpty.isModelStackEmpty()).thenReturn(false);
        Mockito.when(micNonEmpty.peekModel()).thenReturn(parentModel);

        analyser.handle(micNonEmpty, appenderRefModel);

        ArgumentCaptor<DependencyDefinition> captorNonEmpty = ArgumentCaptor.forClass(DependencyDefinition.class);
        Mockito.verify(micNonEmpty).addDependencyDefinition(captorNonEmpty.capture());
        DependencyDefinition ddNonEmpty = captorNonEmpty.getValue();

        // Verify that the depender is the parent model (peeked from the stack)
        Object dependerNonEmpty = dependerField.get(ddNonEmpty);
        assertSame("When the model stack is not empty, the depender must be the parent model",
                parentModel, dependerNonEmpty);

        // Verify that the reference is still the substituted value
        Object referenceNonEmpty = refField.get(ddNonEmpty);
        assertEquals("Reference must be the substituted value", "myAppenderSubstituted", referenceNonEmpty);
    }
}
