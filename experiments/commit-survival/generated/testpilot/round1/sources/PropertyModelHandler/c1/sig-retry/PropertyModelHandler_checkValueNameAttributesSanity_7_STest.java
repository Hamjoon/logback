package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_checkValueNameAttributesSanity_7_STest {

    @Test
    public void testCheckValueNameAttributesSanity() {
        // PropertyModelHandler requires a Context instance in its constructor.
        Context context = new ContextBase();
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // --------------------------------------------------------------------
        // 1. Valid case – both name and value are present.
        // --------------------------------------------------------------------
        PropertyModel valid = new PropertyModel();
        valid.setName("myProp");
        valid.setValue("myValue");
        assertTrue("When both name and value are set the sanity check must succeed",
                handler.checkValueNameAttributesSanity(valid));

        // --------------------------------------------------------------------
        // 2. Invalid case – name is missing.
        // --------------------------------------------------------------------
        PropertyModel missingName = new PropertyModel();
        missingName.setValue("myValue");
        assertFalse("Missing name should cause the sanity check to fail",
                handler.checkValueNameAttributesSanity(missingName));

        // --------------------------------------------------------------------
        // 3. Invalid case – value is missing.
        // --------------------------------------------------------------------
        PropertyModel missingValue = new PropertyModel();
        missingValue.setName("myProp");
        assertFalse("Missing value should cause the sanity check to fail",
                handler.checkValueNameAttributesSanity(missingValue));

        // --------------------------------------------------------------------
        // 4. Invalid case – both name and value are missing.
        // --------------------------------------------------------------------
        PropertyModel empty = new PropertyModel();
        assertFalse("When neither name nor value is set the sanity check must fail",
                handler.checkValueNameAttributesSanity(empty));
    }
}
