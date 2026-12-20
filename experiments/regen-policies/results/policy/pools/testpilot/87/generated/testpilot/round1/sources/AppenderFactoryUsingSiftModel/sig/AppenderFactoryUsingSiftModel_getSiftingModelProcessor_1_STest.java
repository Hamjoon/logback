package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link AppenderFactoryUsingSiftModel#getSiftingModelProcessor(String)}.
 */
public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() {
        // Arrange – create a factory and inject a mock Context (the factory expects a Context)
        AppenderFactoryUsingSiftModel<Appender<?>> factory = new AppenderFactoryUsingSiftModel<>();
        Context mockContext = Mockito.mock(Context.class);
        factory.setContext(mockContext);

        // Act – obtain the processor for an arbitrary value (the value is not used in the
        // implementation of getSiftingModelProcessor, but the method signature requires it)
        AppenderFactoryUsingSiftModel.SiftProcessor<Appender<?>> processor =
                factory.getSiftingModelProcessor("anyValue");

        // Assert – the processor must be non‑null and of the expected inner‑class type
        assertNotNull("Processor should not be null", processor);
        assertThat(processor, instanceOf(AppenderFactoryUsingSiftModel.SiftProcessor.class));

        // The processor should be configured to handle SiftModel objects
        assertEquals("Processor should be bound to SiftModel class",
                SiftModel.class, processor.getModelClass());

        // The processor should expose a non‑null ModelInterpretationContext
        assertNotNull("Processor's ModelInterpretationContext must be non‑null",
                processor.getInterpretationContext());

        // Verify that the ModelInterpretationContext contains a handler for the SiftModel
        // (the handler is registered in the factory's getSiftingModelProcessor implementation)
        assertThat("Interpretation context should contain a handler for SiftModel",
                processor.getInterpretationContext().getModelHandler(SiftModel.class),
                notNullValue());
    }
}
