package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_buildAppender_2_SBTest {

    @Test
    public void testBuildAppender() throws JoranException {
        // -----------------------------------------------------------------
        // 1️⃣  Mock collaborators
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Model mockSiftModel = Mockito.mock(Model.class);          // the original sift model
        Model mockDuplicate = Mockito.mock(Model.class);         // the duplicated model
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockSp = (SiftProcessor<Object>) Mockito.mock(SiftProcessor.class);

        // -----------------------------------------------------------------
        // 2️⃣  Prepare the APPENDER_BAG that the factory expects to find in the MIC
        // -----------------------------------------------------------------
        Map<String, Object> objectMap = new HashMap<>();
        Map<String, Appender<?>> appenderBag = new HashMap<>();
        appenderBag.put("anyKey", mockAppender);
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        Mockito.when(mockMic.getObjectMap()).thenReturn(objectMap);

        // -----------------------------------------------------------------
        // 3️⃣  Stub the SiftProcessor behaviour
        // -----------------------------------------------------------------
        Mockito.when(mockSp.getModelInterpretationContext()).thenReturn(mockMic);
        Mockito.doNothing().when(mockSp).process(Mockito.any(Model.class));
        Mockito.doNothing().when(mockSp).setContext(Mockito.any(Context.class));

        // -----------------------------------------------------------------
        // 4️⃣  Static mock for Model.duplicate(...)
        // -----------------------------------------------------------------
        try (MockedStatic<Model> modelStatic = Mockito.mockStatic(Model.class)) {
            modelStatic.when(() -> Model.duplicate(Mockito.any(Model.class)))
                       .thenReturn(mockDuplicate);

            // -----------------------------------------------------------------
            // 5️⃣  Spy the factory and inject the mocked SiftProcessor
            // -----------------------------------------------------------------
            // The constructor of AppenderFactoryUsingSiftModel requires:
            //   (ModelInterpretationContext mic, Model siftModel, String discriminatingKey)
            AppenderFactoryUsingSiftModel factory = Mockito.spy(
                    new AppenderFactoryUsingSiftModel(mockMic, mockSiftModel, "discriminatingKey")
            );

            // Replace the protected method that creates the SiftProcessor
            Mockito.doReturn(mockSp)
                   .when(factory)
                   .getSiftingModelProcessor(Mockito.anyString());

            // -----------------------------------------------------------------
            // 6️⃣  Execute the method under test
            // -----------------------------------------------------------------
            Appender<?> result = factory.buildAppender(mockContext, "someDiscriminatingValue");

            // -----------------------------------------------------------------
            // 7️⃣  Verify the outcome
            // -----------------------------------------------------------------
            assertNotNull("Appender should be returned", result);
            assertSame("Returned appender must be the one stored in the APPENDER_BAG",
                       mockAppender, result);

            Mockito.verify(mockSp).setContext(mockContext);
            Mockito.verify(mockSp).process(mockDuplicate);
            Mockito.verify(mockMic).addSubstitutionProperty(
                    Mockito.eq("discriminatingKey"),
                    Mockito.eq("someDiscriminatingValue"));
        }
    }
}
