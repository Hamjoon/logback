package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Test for {@link DefaultProcessor#process(Model)}.
 *
 * The test creates a simple {@link NamedComponentModel} that refers to a
 * dummy component class. After processing, the {@link DefaultProcessor}
 * is expected to instantiate the component and store it in the supplied
 * {@link Context} under the model's name.
 */
public class DefaultProcessor_process_3_STest {

    /** A trivial component class used only for instantiation by the processor. */
    public static class DummyComponent {
        // no‑op
    }

    @Test
    public void testProcess() {
        // ----- arrange -------------------------------------------------------
        // Build a model that describes a component named "dummy" of type DummyComponent.
        NamedComponentModel model = new NamedComponentModel();
        model.setName("dummy");
        model.setClassName(DummyComponent.class.getName());

        // Mock the Logback Context – we only care that putObject is invoked.
        Context mockContext = Mockito.mock(Context.class);
        // Mock the ModelInterpretationContext – the processor needs it but the test does not use it.
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Create the processor with the mocked dependencies.
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // ----- act -----------------------------------------------------------
        processor.process(model);

        // ----- assert --------------------------------------------------------
        // Verify that the processor instantiated DummyComponent and stored it
        // in the context under the key "dummy".
        Mockito.verify(mockContext).putObject(eq("dummy"), any(DummyComponent.class));
    }
}
