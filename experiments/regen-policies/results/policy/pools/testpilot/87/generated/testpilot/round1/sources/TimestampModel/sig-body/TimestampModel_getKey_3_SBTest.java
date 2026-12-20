// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.TimestampModel
// public String getKey()
// public String getKey() {
//         return getName();
//     }
public class TimestampModel_getKey_3_SBTest {

    @Test
    public void testGetKey() {
        // Create a real instance of TimestampModel and spy on it
        TimestampModel model = Mockito.spy(new TimestampModel());

        // Stub the getName() method to return a known value
        String expectedKey = "testTimestampKey";
        Mockito.doReturn(expectedKey).when(model).getName();

        // Invoke getKey() which should delegate to getName()
        String actualKey = model.getKey();

        // Verify that getKey() returns the stubbed value
        assertEquals("getKey() should return the value from getName()", expectedKey, actualKey);

        // Additionally, verify that getName() was indeed called once
        Mockito.verify(model, Mockito.times(1)).getName();
    }
}
