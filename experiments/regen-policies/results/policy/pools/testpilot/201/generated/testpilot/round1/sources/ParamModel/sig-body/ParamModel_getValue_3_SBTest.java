// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

// ch.qos.logback.core.model.ParamModel
// public String getValue()
// public String getValue() {
//         return value;
//     }
public class ParamModel_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create a fresh instance
        ParamModel param = new ParamModel();

        // By default the value should be null
        assertNull("Initial value should be null", param.getValue());

        // Use reflection to set the private 'value' field
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String expected = "testValue";
        valueField.set(param, expected);

        // Verify that getValue returns the value we injected
        assertEquals("Value should be returned correctly", expected, param.getValue());
    }
}
