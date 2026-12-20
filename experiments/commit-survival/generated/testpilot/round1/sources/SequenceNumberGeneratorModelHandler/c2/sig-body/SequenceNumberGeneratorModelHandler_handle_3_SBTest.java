package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

/**
 * Tests {@link SequenceNumberGeneratorModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SequenceNumberGeneratorModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext that the handler interacts with.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // Mock the Logback Context that will be injected into the generator.
        Context context = Mockito.mock(Context.class);
        // Mock the model that carries the class name.
        SequenceNumberGeneratorModel model = Mockito.mock(SequenceNumberGeneratorModel.class);

        // Use a concrete, non‑abstract SequenceNumberGenerator implementation.
        String className = BasicSequenceNumberGenerator.class.getName();

        // The model returns the fully‑qualified class name.
        Mockito.when(model.getClassName()).thenReturn(className);
        // The interpreter simply returns the same name for imports.
        Mockito.when(mic.getImport(className)).thenReturn(className);

        // Create the handler and inject the mocked Context.
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();
        handler.setContext(context);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert --------------------------------------------------------
        // Verify that the handler pushed a SequenceNumberGenerator onto the stack.
        Mockito.verify(mic).pushObject(Mockito.argThat(new ArgumentMatcher<Object>() {
            @Override
            public boolean matches(Object argument) {
                // It must be a SequenceNumberGenerator.
                if (!(argument instanceof SequenceNumberGenerator)) {
                    return false;
                }
                // It must be the concrete BasicSequenceNumberGenerator we expect.
                if (!(argument instanceof BasicSequenceNumberGenerator)) {
                    return false;
                }
                BasicSequenceNumberGenerator gen = (BasicSequenceNumberGenerator) argument;
                // The generator's context must be the mock we supplied.
                return gen.getContext() == context;
            }

            @Override
            public String toString() {
                return "a BasicSequenceNumberGenerator with the injected Context";
            }
        }));
    }
}
