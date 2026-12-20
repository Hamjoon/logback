package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class TimestampModel_setKey_4_SBTest {

    @Test
    public void testSetKey() {
        // Arrange: create a real instance and spy on it
        TimestampModel model = new TimestampModel();
        TimestampModel spyModel = Mockito.spy(model);
        String expectedKey = "myTimestampKey";

        // Act: invoke the method under test
        spyModel.setKey(expectedKey);

        // Assert: verify that setName was delegated to with the same argument
        Mockito.verify(spyModel, Mockito.times(1)).setName(expectedKey);

        // Additionally, check that the name was actually stored (if a getter exists)
        // TimestampModel inherits a getName() method from its superclass.
        // If getName() is not present, the verification above is sufficient.
        try {
            // Use reflection to call getName() safely
            java.lang.reflect.Method getNameMethod = spyModel.getClass().getMethod("getName");
            Object actualName = getNameMethod.invoke(spyModel);
            assertThat(actualName, is((Object) expectedKey));
        } catch (NoSuchMethodException e) {
            // No getter – nothing more to assert
        } catch (Exception e) {
            fail("Unexpected exception while invoking getName(): " + e);
        }
    }
}
