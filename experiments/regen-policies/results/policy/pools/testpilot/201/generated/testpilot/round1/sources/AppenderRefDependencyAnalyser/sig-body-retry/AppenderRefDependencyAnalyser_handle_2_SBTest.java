package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;

public class AppenderRefDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – common objects
        // -----------------------------------------------------------------
        // mock a Context required by the analyser's constructor
        Context context = mock(Context.class);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // mock the AppenderRefModel that will be passed to the handler
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn("myAppender");

        // the substitution performed by mic.subst(...)
        when(mic.subst("myAppender")).thenReturn("myAppenderSubstituted");

        // -----------------------------------------------------------------
        // 1️⃣  mic.isModelStackEmpty() == true  → depender should be the
        //     AppenderRefModel itself
        // -----------------------------------------------------------------
        when(mic.isModelStackEmpty()).thenReturn(true);

        // invoke the method under test
        analyser.handle(mic, appenderRefModel);

        // capture the DependencyDefinition that was added
        ArgumentCaptor<DependencyDefinition> captor1 = ArgumentCaptor.forClass(DependencyDefinition.class);
        verify(mic).addDependencyDefinition(captor1.capture());

        DependencyDefinition dd1 = captor1.getValue();
        // verify that the dependant (depender) is the appenderRefModel itself
        assertSame(
                "When the model stack is empty the depender must be the AppenderRefModel",
                appenderRefModel,
                dd1.getDepender()
        );
        // verify that the reference has been substituted
        assertEquals("myAppenderSubstituted", dd1.getReference());

        // -----------------------------------------------------------------
        // 2️⃣  mic.isModelStackEmpty() == false → depender should be the
        //     model on top of the stack (mic.peekModel())
        // -----------------------------------------------------------------
        // reset interactions on the mock to start fresh
        reset(mic);
        // re‑stub the methods that are needed for the second call
        when(mic.subst("myAppender")).thenReturn("myAppenderSubstituted");
        when(mic.isModelStackEmpty()).thenReturn(false);
        Model parentModel = mock(Model.class);
        when(mic.peekModel()).thenReturn(parentModel);

        // invoke the method again
        analyser.handle(mic, appenderRefModel);

        // capture the second DependencyDefinition
        ArgumentCaptor<DependencyDefinition> captor2 = ArgumentCaptor.forClass(DependencyDefinition.class);
        verify(mic).addDependencyDefinition(captor2.capture());

        DependencyDefinition dd2 = captor2.getValue();
        // now the depender must be the parent model returned by peekModel()
        assertSame(
                "When the model stack is not empty the depender must be the parent model",
                parentModel,
                dd2.getDepender()
        );
        // the reference must still be the substituted value
        assertEquals("myAppenderSubstituted", dd2.getReference());
    }
}
