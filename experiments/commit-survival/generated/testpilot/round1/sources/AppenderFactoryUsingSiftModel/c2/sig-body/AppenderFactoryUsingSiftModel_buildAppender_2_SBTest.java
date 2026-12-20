package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_buildAppender_2_SBTest {

    @Test
    public void testBuildAppender() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context – it is only passed through to the SiftProcessor.
        Context mockContext = Mockito.mock(Context.class);

        // Mock the Appender that we expect to be returned.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Prepare the appender bag that the ModelInterpretationContext will expose.
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put("anyKey", mockAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);

        // Mock ModelInterpretationContext to return the prepared object map.
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockMic.getObjectMap()).thenReturn(objectMap);
        // addSubstitutionProperty is void – just verify later that it was called.
        Mockito.doNothing().when(mockMic).addSubstitutionProperty(Mockito.anyString(), Mockito.anyString());

        // Mock SiftProcessor – the core collaborator.
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockSp = (SiftProcessor<Object>) Mockito.mock(SiftProcessor.class);
        Mockito.when(mockSp.getModelInterpretationContext()).thenReturn(mockMic);
        Mockito.doNothing().when(mockSp).setContext(Mockito.any(Context.class));
        Mockito.doNothing().when(mockSp).process(Mockito.any(Model.class));

        // Create a real factory instance (raw type to avoid generic hassles).
        @SuppressWarnings("rawtypes")
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // Use reflection to inject the required private fields:
        // 1. discriminatingKey – any non‑null value is fine.
        // 2. siftModel – we set it to null; Model.duplicate(null) safely returns null.
        Field keyField = AppenderFactoryUsingSiftModel.class.getDeclaredField("discriminatingKey");
        keyField.setAccessible(true);
        keyField.set(factory, "myKey");

        Field modelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        modelField.setAccessible(true);
        modelField.set(factory, null); // Model.duplicate(null) will be called but is harmless.

        // Spy the factory so we can stub the protected getSiftingModelProcessor method.
        @SuppressWarnings("unchecked")
        AppenderFactoryUsingSiftModel<Object> spyFactory = (AppenderFactoryUsingSiftModel<Object>) Mockito.spy(factory);
        Mockito.doReturn(mockSp).when(spyFactory).getSiftingModelProcessor(Mockito.anyString());

        // ----- Act -----------------------------------------------------------
        Appender<Object> result = spyFactory.buildAppender(mockContext, "someValue");

        // ----- Assert ---------------------------------------------------------
        assertNotNull("The returned appender should not be null", result);
        assertSame("The returned appender must be the one stored in the appender bag", mockAppender, result);

        // Verify that the substitution property was added with the correct key/value.
        Mockito.verify(mockMic).addSubstitutionProperty("myKey", "someValue");
        // Verify that the processor received the context and was asked to process a model.
        Mockito.verify(mockSp).setContext(mockContext);
        Mockito.verify(mockSp).process(Mockito.isNull()); // duplicate(null) yields null
    }
}
