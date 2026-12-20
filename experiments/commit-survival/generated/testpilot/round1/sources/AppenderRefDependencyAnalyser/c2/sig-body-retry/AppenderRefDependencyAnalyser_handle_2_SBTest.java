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
        // Scenario 1 – the model stack is empty → the depender should be the
        // AppenderRefModel itself.
        // -----------------------------------------------------------------
        ModelInterpretationContext micEmpty = Mockito.mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");
        Mockito.when(micEmpty.subst("myAppender")).thenReturn("myAppenderSubstituted");
        Mockito.when(micEmpty.isModelStackEmpty()).thenReturn(true);

        // the analyser needs a Context – we can supply a mock
        Context mockContext = Mockito.mock(Context.class);
        new AppenderRefDependencyAnalyser(mockContext).handle(micEmpty, appenderRefModel);

        // capture the DependencyDefinition that was added
        ArgumentCaptor<DependencyDefinition> captorEmpty = ArgumentCaptor.forClass(DependencyDefinition.class);
        Mockito.verify(micEmpty).addDependencyDefinition(captorEmpty.capture());
        DependencyDefinition ddEmpty = captorEmpty.getValue();

        // assertions for the empty‑stack case
        assertThat(ddEmpty.getDepender(), sameInstance(appenderRefModel));

        // use reflection to read the (private) dependency field – this works
        // regardless of the actual getter name in the production class
        Field depFieldEmpty = ddEmpty.getClass().getDeclaredField("dependency");
        depFieldEmpty.setAccessible(true);
        String dependencyEmpty = (String) depFieldEmpty.get(ddEmpty);
        assertThat(dependencyEmpty, equalTo("myAppenderSubstituted"));

        // -----------------------------------------------------------------
        // Scenario 2 – the model stack is NOT empty → the depender should be
        // the model returned by mic.peekModel().
        // -----------------------------------------------------------------
        ModelInterpretationContext micNonEmpty = Mockito.mock(ModelInterpretationContext.class);
        Model parentModel = Mockito.mock(Model.class);
        // reuse the same appenderRefModel stub
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");
        Mockito.when(micNonEmpty.subst("myAppender")).thenReturn("myAppenderSubstituted");
        Mockito.when(micNonEmpty.isModelStackEmpty()).thenReturn(false);
        Mockito.when(micNonEmpty.peekModel()).thenReturn(parentModel);

        new AppenderRefDependencyAnalyser(mockContext).handle(micNonEmpty, appenderRefModel);

        // capture the DependencyDefinition that was added
        ArgumentCaptor<DependencyDefinition> captorNonEmpty = ArgumentCaptor.forClass(DependencyDefinition.class);
        Mockito.verify(micNonEmpty).addDependencyDefinition(captorNonEmpty.capture());
        DependencyDefinition ddNonEmpty = captorNonEmpty.getValue();

        // assertions for the non‑empty‑stack case
        assertThat(ddNonEmpty.getDepender(), sameInstance(parentModel));

        Field depFieldNonEmpty = ddNonEmpty.getClass().getDeclaredField("dependency");
        depFieldNonEmpty.setAccessible(true);
        String dependencyNonEmpty = (String) depFieldNonEmpty.get(ddNonEmpty);
        assertThat(dependencyNonEmpty, equalTo("myAppenderSubstituted"));
    }
}
