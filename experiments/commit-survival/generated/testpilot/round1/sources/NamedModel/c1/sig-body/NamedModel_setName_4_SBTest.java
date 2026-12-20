package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NamedModel_setName_4_SBTest {

    @Test
    public void testSetName() {
        NamedModel model = new NamedModel();

        // set a non‑null name and verify the internal field
        String expected = "myLogger";
        model.setName(expected);
        try {
            java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            Object actual = nameField.get(model);
            assertEquals(expected, actual);
        } catch (Exception e) {
            fail("Reflection failed while checking non‑null name: " + e);
        }

        // set null and verify the field is cleared
        model.setName(null);
        try {
            java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            Object actual = nameField.get(model);
            assertNull(actual);
        } catch (Exception e) {
            fail("Reflection failed while checking null name: " + e);
        }
    }
}
