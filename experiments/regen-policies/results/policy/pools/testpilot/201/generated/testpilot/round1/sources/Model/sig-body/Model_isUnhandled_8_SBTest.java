package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class Model_isUnhandled_8_SBTest {

    @Test
    public void testIsUnhandled() throws Exception {
        Model model = new Model();

        // Access the private 'handled' field via reflection
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Scenario 1: handled = true => isUnhandled() should be false
        handledField.setBoolean(model, true);
        assertThat("When handled is true, isUnhandled() must return false",
                model.isUnhandled(), Matchers.is(false));

        // Scenario 2: handled = false => isUnhandled() should be true
        handledField.setBoolean(model, false);
        assertThat("When handled is false, isUnhandled() must return true",
                model.isUnhandled(), Matchers.is(true));
    }
}
