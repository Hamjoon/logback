package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Unit test for {@link AppenderFactoryUsingSiftModel#buildAppender(Context, String)}.
 * The test verifies that the method returns the first {@link Appender} found in the
 * {@code APPENDER_BAG} that the {@link ModelInterpretationContext} provides.
 */
public class AppenderFactoryUsingSiftModel_buildAppender_2_SBTest {

    /**
     * A concrete subclass that allows us to inject a mocked {@link SiftProcessor}.
     */
    private static class TestableAppenderFactory extends AppenderFactoryUsingSiftModel<Object> {
        private final SiftProcessor<Object> processor;

        TestableAppenderFactory(SiftProcessor<Object> processor) {
            this.processor = processor;
        }

        @Override
        protected SiftProcessor<Object> getSiftingModelProcessor(String discriminatingValue) {
            return processor;
        }
    }

    @Test
    public void testBuildAppender() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context – it is not used directly by the method under test.
        Context mockContext = Mockito.mock(Context.class);

        // Mock the Appender that we expect to be returned.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Prepare the APPENDER_BAG map that the ModelInterpretationContext will expose.
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put("anyKey", mockAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);

        // Mock the ModelInterpretationContext to return the prepared object map.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getObjectMap()).thenReturn(objectMap);
        // The method adds a substitution property – we don't need any behaviour.
        Mockito.doNothing().when(mic).addSubstitutionProperty(Mockito.anyString(), Mockito.anyString());

        // Mock the SiftProcessor to return the mocked ModelInterpretationContext.
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = (SiftProcessor<Object>) Mockito.mock(SiftProcessor.class);
        Mockito.when(mockProcessor.getModelInterpretationContext()).thenReturn(mic);
        Mockito.doNothing().when(mockProcessor).setContext(Mockito.any(Context.class));
        Mockito.doNothing().when(mockProcessor).process(Mockito.any());

        // Instantiate the testable factory and inject a non‑null SiftModel (required by Model.duplicate).
        TestableAppenderFactory factory = new TestableAppenderFactory(mockProcessor);
        // The field names are taken from the source snippet; they are private, so we set them via reflection.
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, new SiftModel()); // any non‑null model works for the duplicate call

        Field discriminatingKeyField = AppenderFactoryUsingSiftModel.class.getDeclaredField("discriminatingKey");
        discriminatingKeyField.setAccessible(true);
        discriminatingKeyField.set(factory, "testKey");

        // ----- Act -----------------------------------------------------------
        Appender<Object> result = factory.buildAppender(mockContext, "someValue");

        // ----- Assert --------------------------------------------------------
        assertNotNull("The returned appender should not be null", result);
        assertSame("The returned appender should be the one stored in the APPENDER_BAG", mockAppender, result);
    }
}
