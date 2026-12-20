package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ParamModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // create a fresh instance
        ParamModel param = new ParamModel();

        // access the private 'value' field via reflection
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // set initial value and capture hashCode
        valueField.set(param, "firstValue");
        int hashBeforeChange = param.hashCode();

        // hashCode must be stable when the object state does not change
        int hashRepeated = param.hashCode();
        assertEquals("hashCode should be stable when the value does not change", hashBeforeChange, hashRepeated);

        // change the value and compute a new hashCode
        valueField.set(param, "secondValue");
        int hashAfterChange = param.hashCode();

        // the hashCode must reflect the change in the 'value' field
        assertNotEquals("hashCode should change when the value field changes", hashBeforeChange, hashAfterChange);
    }
}
