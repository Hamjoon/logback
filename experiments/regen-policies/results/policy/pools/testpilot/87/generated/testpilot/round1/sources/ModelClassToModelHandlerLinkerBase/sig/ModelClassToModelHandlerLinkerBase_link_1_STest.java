package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * Tests that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers the
 * expected model‑to‑handler mappings on the supplied {@link DefaultProcessor}.
 */
public class ModelClassToModelHandlerLinkerBase_link_1_STest {

    @Test
    public void testLink() {
        // Arrange: a mock DefaultProcessor that will record calls to addHandler(...)
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);

        // Act: invoke the linking logic
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase();
        linker.link(mockProcessor);

        // Assert: verify that a handler was registered for a representative subset of model classes.
        // The exact method name on DefaultProcessor is {@code addHandler(Class, Object)} – we verify
        // the call using Mockito's argument matchers.
        verify(mockProcessor).addHandler(eq(IfModel.class), any(IfModelHandler.class));
        verify(mockProcessor).addHandler(eq(ThenModel.class), any(ThenModelHandler.class));
        verify(mockProcessor).addHandler(eq(ElseModel.class), any(ElseModelHandler.class));
        verify(mockProcessor).addHandler(eq(ImportModel.class), any(ImportModelHandler.class));
        verify(mockProcessor).addHandler(eq(PropertyModel.class), any(PropertyModelHandler.class));
    }
}
