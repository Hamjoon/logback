package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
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

        // build a SiftModel with known values
        String discriminatorKey = "myKey";
        String discriminatorValueProperty = "myProp";
        String defaultDiscriminatorValue = "defaultVal";

        AppenderModel appenderModel = new AppenderModel();
        // the AppenderModel does not need any configuration for this test
        List<AppenderModel> siftAppenders = Collections.singletonList(appenderModel);

        SiftModel siftModel = new SiftModel();
        siftModel.setDiscriminatorKey(discriminatorKey);
        siftModel.setDiscriminatorValueProperty(discriminatorValueProperty);
        siftModel.setDefaultDiscriminatorValue(defaultDiscriminatorValue);
        siftModel.setSiftAppenders(siftAppenders);

        // mock ModelInterpretationContext to return the above SiftModel
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getModel()).thenReturn(siftModel);

        // ----- act -----------------------------------------------------------
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mic);

        // ----- assert --------------------------------------------------------
        assertNotNull("Handler must not be null", handler);

        // Verify that the handler's context is the one we supplied
        assertSame("Context should be set on the handler", mockContext, handler.getContext());

        // Use reflection to read the private fields that are populated from the model
        // (the field names are taken from the Logback source)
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
