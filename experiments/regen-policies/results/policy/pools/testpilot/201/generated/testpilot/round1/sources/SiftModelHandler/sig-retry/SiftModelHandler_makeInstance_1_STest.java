package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context (no behaviour needed, just a placeholder)
        Context mockContext = Mockito.mock(Context.class);

        // values that the handler should copy from the model
        String discriminatorKey = "myKey";
        String discriminatorValueProperty = "myProp";
        String defaultDiscriminatorValue = "defaultVal";

        AppenderModel appenderModel = new AppenderModel(); // no special config needed
        List<AppenderModel> siftAppenders = Collections.singletonList(appenderModel);

        // create a mock SiftModel and stub its getters
        SiftModel mockSiftModel = Mockito.mock(SiftModel.class);
        Mockito.when(mockSiftModel.getDiscriminatorKey()).thenReturn(discriminatorKey);
        Mockito.when(mockSiftModel.getDiscriminatorValueProperty()).thenReturn(discriminatorValueProperty);
        Mockito.when(mockSiftModel.getDefaultDiscriminatorValue()).thenReturn(defaultDiscriminatorValue);
        Mockito.when(mockSiftModel.getSiftAppenders()).thenReturn(siftAppenders);

        // create a ModelInterpretationContext that returns the mock model.
        // The concrete class is abstract in the Logback sources, so we provide an
        // anonymous subclass that implements the required method.
        ModelInterpretationContext mic = new ModelInterpretationContext() {
            @Override
            public Model getModel() {
                return mockSiftModel;
            }
        };

        // ----- act -----------------------------------------------------------
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mic);

        // ----- assert --------------------------------------------------------
        assertNotNull("Handler must not be null", handler);
        assertSame("Context should be set on the handler", mockContext, handler.getContext());

        // Verify that the private fields have been populated from the model
        Field keyField = SiftModelHandler.class.getDeclaredField("discriminatorKey");
        keyField.setAccessible(true);
        assertEquals("Discriminator key should be copied from model",
                discriminatorKey, keyField.get(handler));

        Field valuePropField = SiftModelHandler.class.getDeclaredField("discriminatorValueProperty");
        valuePropField.setAccessible(true);
        assertEquals("Discriminator value property should be copied from model",
                discriminatorValueProperty, valuePropField.get(handler));

        Field defaultValField = SiftModelHandler.class.getDeclaredField("defaultDiscriminatorValue");
        defaultValField.setAccessible(true);
        assertEquals("Default discriminator value should be copied from model",
                defaultDiscriminatorValue, defaultValField.get(handler));

        Field siftAppendersField = SiftModelHandler.class.getDeclaredField("siftAppenders");
        siftAppendersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<AppenderModel> actualAppenders = (List<AppenderModel>) siftAppendersField.get(handler);
        assertEquals("Sift appenders list should be copied from model",
                siftAppenders, actualAppenders);
    }
}
