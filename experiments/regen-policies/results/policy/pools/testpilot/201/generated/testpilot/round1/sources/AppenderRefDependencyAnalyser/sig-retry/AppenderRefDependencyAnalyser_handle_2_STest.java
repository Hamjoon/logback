package ch.qos.logback.core.model.processor;

// ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser
// public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle_nonAppenderRefModel_noInteraction() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the required Context for the analyser's constructor
        Context contextMock = Mockito.mock(Context.class);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(contextMock);

        // Load the ModelInterpretationContext class via reflection (avoids a direct compile‑time dependency)
        Class<?> micClass = Class.forName("ch.qos.logback.core.model.ModelInterpretationContext");
        Object micMock = Mockito.mock(micClass);

        // A generic Model mock that is NOT an AppenderRefModel
        Model modelMock = Mockito.mock(Model.class);

        // Act ----------------------------------------------------------------
        // Obtain the handle method reflectively and invoke it
        Method handleMethod = AppenderRefDependencyAnalyser.class.getMethod("handle", micClass, Model.class);
        try {
            handleMethod.invoke(analyser, micMock, modelMock);
        } catch (InvocationTargetException ite) {
            // If the underlying method throws a checked exception, re‑throw its cause
            Throwable cause = ite.getCause();
            if (cause instanceof ModelHandlerException) {
                throw (ModelHandlerException) cause;
            } else if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else {
                throw ite;
            }
        }

        // Assert ---------------------------------------------------------------
        // The analyser should not have interacted with the ModelInterpretationContext
        Mockito.verifyZeroInteractions(micMock);
    }
}
