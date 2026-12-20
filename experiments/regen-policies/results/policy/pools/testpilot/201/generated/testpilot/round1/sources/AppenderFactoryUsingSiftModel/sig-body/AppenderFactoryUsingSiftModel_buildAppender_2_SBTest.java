package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.sift.SiftProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_buildAppender_2_SBTest {

    @Test
    public void testBuildAppender() throws JoranException {
        // Mocks for the collaborators
        Context mockContext = Mockito.mock(Context.class);
        SiftProcessor<?> mockSp = Mockito.mock(SiftProcessor.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Model mockDuplicate = Mockito.mock(Model.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Prepare the APPENDER_BAG that the factory expects to find in the MIC
        Map<String, Object> objectMap = new HashMap<>();
        Map<String, Appender<?>> appenderBag = new HashMap<>();
        appenderBag.put("anyKey", mockAppender);
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        Mockito.when(mockMic.getObjectMap()).thenReturn(objectMap);

        // Stub the SiftProcessor behaviour
        Mockito.when(mockSp.getModelInterpretationContext()).thenReturn(mockMic);
        // The process method is void – just verify that it can be called without side‑effects
        Mockito.doNothing().when(mockSp).process(Mockito.any(Model.class));
        Mockito.doNothing().when(mockSp).setContext(Mockito.any(Context.class));

        // Spy the factory so we can replace the protected getSiftingModelProcessor method
        AppenderFactoryUsingSiftModel factory = Mockito.spy(new AppenderFactoryUsingSiftModel());
        // The factory internally calls Model.duplicate(siftModel); we let it return a dummy model
        Mockito.mockStatic(Model.class).when(() -> Model.duplicate(Mockito.any(Model.class)))
                .thenReturn(mockDuplicate);
        // Stub the protected method to return our mock SiftProcessor
        Mockito.doReturn(mockSp).when(factory).getSiftingModelProcessor(Mockito.anyString());

        // Execute the method under test
        Appender<?> result = factory.buildAppender(mockContext, "someDiscriminatingValue");

        // Verify interactions and result
        assertNotNull("Appender should be returned", result);
        assertSame("Returned appender must be the one stored in the APPENDER_BAG", mockAppender, result);
        Mockito.verify(mockSp).setContext(mockContext);
        Mockito.verify(mockSp).process(mockDuplicate);
        Mockito.verify(mockMic).addSubstitutionProperty(Mockito.anyString(), Mockito.eq("someDiscriminatingValue"));
    }
}
