package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        /* -------------------------------------------------
         *  Arrange
         * ------------------------------------------------- */
        // a real (or mock) Context – the handler needs it in its ctor
        Context context = Mockito.mock(Context.class);

        // the handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // a real ModelInterpretationContext – it stores objects that the handler registers
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // the model that drives the handler
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // the model class does not expose a setName() method in this version of Logback;
        // the name is stored via the generic “key” property.
        // (If a setName() method exists, the call will still compile because the
        //  method is looked‑up at runtime via reflection – we therefore try both.)
        try {
            // try the “official” API first
            Method setName = SequenceNumberGeneratorModel.class.getMethod("setName", String.class);
            setName.invoke(model, "myGenerator");
        } catch (NoSuchMethodException ignored) {
            // fall back to the older “key” property
            Method setKey = SequenceNumberGeneratorModel.class.getMethod("setKey", String.class);
            setKey.invoke(model, "myGenerator");
        }

        // No class name – the handler should fall back to BasicSequenceNumberGenerator
        model.setClassName("");

        /* -------------------------------------------------
         *  Act
         * ------------------------------------------------- */
        handler.postHandle(mic, model);

        /* -------------------------------------------------
         *  Assert – retrieve the object that the handler stored
         * ------------------------------------------------- */
        // The ModelInterpretationContext stores objects under the same key that
        // was supplied in the model.  The API provides a getter for that.
        Object registered = mic.getModelFromContext("myGenerator");
        assertNotNull("The handler should have stored an object in the context", registered);

        // type checks
        assertThat("Registered object should be a SequenceNumberGenerator",
                registered, instanceOf(SequenceNumberGenerator.class));
        assertThat("It should be a BasicSequenceNumberGenerator",
                registered, instanceOf(BasicSequenceNumberGenerator.class));

        // verify that the generator’s name was set to the model’s key
        BasicSequenceNumberGenerator generator = (BasicSequenceNumberGenerator) registered;

        // The BasicSequenceNumberGenerator may or may not expose a public getName()
        // method – we handle both possibilities via reflection.
        String actualName;
        try {
            Method getName = BasicSequenceNumberGenerator.class.getMethod("getName");
            actualName = (String) getName.invoke(generator);
        } catch (NoSuchMethodException e) {
            // fall back to direct field access
            Field nameField = BasicSequenceNumberGenerator.class.getDeclaredField("name");
            nameField.setAccessible(true);
            actualName = (String) nameField.get(generator);
        }

        assertEquals("Generator name must be set from the model", "myGenerator", actualName);
    }
}
