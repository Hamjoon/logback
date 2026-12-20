package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefaultProcessor_process_3_STest {

    /**
     * Verifies that {@link DefaultProcessor#process(Model)} correctly instantiates a
     * {@link NamedComponentModel}'s component, injects the {@link Context} into it and
     * stores the created instance back into the model.
     *
     * The test uses a simple dummy component that extends {@link ContextAwareBase}
     * so that we can inspect the injected context.
     */
    @Test
    public void testProcess() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock Context and a DefaultProcessor wired with it
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        // DefaultProcessor requires a Context and a ModelInterpretationContext in its constructor
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // ------------------------------------------------------------
        // Arrange – a NamedComponentModel that refers to a dummy component
        // ------------------------------------------------------------
        NamedComponentModel model = new NamedComponentModel();
        model.setName("dummy");
        model.setClassName(DummyComponent.class.getName());

        // ------------------------------------------------------------
        // Act – process the model
        // ------------------------------------------------------------
        processor.process(model);

        // ------------------------------------------------------------
        // Assert – the component has been created and wired correctly
        // ------------------------------------------------------------
        // The concrete API of NamedComponentModel may vary between Logback versions.
        // To stay compatible we obtain the component via reflection.
        Method getComponentMethod = null;
        try {
            getComponentMethod = model.getClass().getMethod("getComponent");
        } catch (NoSuchMethodException e) {
            // older versions expose the component via getObject()
            getComponentMethod = model.getClass().getMethod("getObject");
        }
        Object component = getComponentMethod.invoke(model);

        assertNotNull("Component should have been instantiated", component);
        assertTrue("Component should be an instance of DummyComponent",
                component instanceof DummyComponent);

        // The dummy component extends ContextAwareBase, therefore we can retrieve the context
        Context injectedContext = ((ContextAwareBase) component).getContext();
        assertSame("The injected context must be the same instance that was set on the processor",
                mockContext, injectedContext);
    }

    /**
     * A minimal component used only for the purpose of this test.
     * It extends {@link ContextAwareBase} so that the processor can inject the
     * {@link Context} via the standard {@code setContext} method.
     */
    public static class DummyComponent extends ContextAwareBase {
        // No additional behaviour required for the test
    }
}
