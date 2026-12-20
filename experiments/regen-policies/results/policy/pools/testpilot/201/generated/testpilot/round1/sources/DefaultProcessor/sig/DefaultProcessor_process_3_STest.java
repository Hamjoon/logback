package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests for {@link DefaultProcessor#process(Model)}.
 */
public class DefaultProcessor_process_3_STest {

    @Test
    public void testProcess() {
        // ----- arrange -------------------------------------------------------
        // a mock Context – the processor only needs a Context to satisfy the
        // ContextAwareBase contract; its behaviour is not relevant for this test
        Context mockContext = Mockito.mock(Context.class);

        // a spy of the processor so that we can verify the logging calls made
        // by the inherited ContextAwareBase methods (addInfo, addError, …)
        DefaultProcessor processor = Mockito.spy(new DefaultProcessor());
        processor.setContext(mockContext);

        // a simple model instance; NamedComponentModel is a concrete implementation
        // of the Model interface used by Logback configuration processing
        NamedComponentModel model = new NamedComponentModel();
        model.setName("testComponent");

        // ----- act -----------------------------------------------------------
        // invoke the method under test
        processor.process(model);

        // ----- assert --------------------------------------------------------
        // The DefaultProcessor logs an informational message that contains the
        // name of the component it is processing.  Verify that such a message
        // was indeed emitted.
        Mockito.verify(processor, Mockito.atLeastOnce())
               .addInfo(argThat(new ArgumentMatcher<String>() {
                   @Override
                   public boolean matches(String msg) {
                       return msg != null && msg.contains("testComponent");
                   }
               }));
    }
}
