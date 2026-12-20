package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderFactoryUsingSiftModel_buildAppender_2_SBTest {

    @Test
    public void testBuildAppender() throws JoranException, NoSuchFieldException, IllegalAccessException {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context that will be passed to the factory
        Context mockContext = mock(Context.class);

        // Create a real (but empty) SiftModel – the factory only needs a non‑null instance
        SiftModel siftModel = new SiftModel();

        // Create the factory under test
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // Inject the siftModel into the factory (the field is package‑private in the real class)
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(factory, siftModel);

        // Also inject a discriminating key that the factory will use when adding a substitution property
        String discriminatingKey = "myKey";
        Field keyField = AppenderFactoryUsingSiftModel.class.getDeclaredField("discriminatingKey");
        keyField.setAccessible(true);
        keyField.set(factory, discriminatingKey);

        // Mock the SiftProcessor that the factory obtains via getSiftingModelProcessor(...)
        @SuppressWarnings("unchecked")
        SiftProcessor<Appender<?>> mockProcessor = mock(SiftProcessor.class);
        // Mock the ModelInterpretationContext that the processor returns
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);

        // Stub the processor behaviour
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        // setContext is void – just verify later that it was called
        doNothing().when(mockProcessor).setContext(mockContext);
        // process is void – we just let it be a no‑op
        doNothing().when(mockProcessor).process(any());

        // Prepare the object map that the ModelInterpretationContext will expose.
        // It must contain an entry JoranConstants.APPENDER_BAG -> Map<String,Appender>
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        Map<String, Appender<?>> appenderBag = new HashMap<>();
        appenderBag.put("someId", mockAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);

        // Stub the factory's protected method that creates the processor
        AppenderFactoryUsingSiftModel spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());

        // ----- Act -----------------------------------------------------------
        Appender<?> result = spyFactory.buildAppender(mockContext, "discriminatingValue");

        // ----- Assert ---------------------------------------------------------
        // The returned appender should be the one we placed in the bag
        assertSame("The factory should return the first appender from the bag", mockAppender, result);

        // Verify that the processor received the correct context
        verify(mockProcessor, times(1)).setContext(mockContext);

        // Verify that the substitution property was added with the correct key/value
        verify(mockMic, times(1)).addSubstitutionProperty(discriminatingKey, "discriminatingValue");

        // Verify that the processor's process method was invoked with a duplicated model
        ArgumentCaptor<Object> modelCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockProcessor, times(1)).process(modelCaptor.capture());
        assertNotNull("The model passed to process() must not be null", modelCaptor.getValue());
    }
}
