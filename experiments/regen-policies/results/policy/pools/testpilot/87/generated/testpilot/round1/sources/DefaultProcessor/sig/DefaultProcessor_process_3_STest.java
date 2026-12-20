package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.NamedComponentModel;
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

        // Create the processor and inject the mocked context.
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        processor.process(model);

        // ----- assert --------------------------------------------------------
        // Verify that the processor instantiated DummyComponent and stored it
        // in the context under the key "dummy".
        Mockito.verify(mockContext).putObject(eq("dummy"), any(DummyComponent.class));
    }
}
