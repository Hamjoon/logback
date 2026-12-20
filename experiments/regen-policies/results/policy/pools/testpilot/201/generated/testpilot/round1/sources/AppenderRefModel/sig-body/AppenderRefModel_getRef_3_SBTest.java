package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class AppenderRefModel_getRef_3_SBTest {

    @Test
    public void testGetRef() throws Exception {
        // Create a fresh instance – the default ref should be null.
        AppenderRefModel model = new AppenderRefModel();
        assertThat("Initial ref should be null", model.getRef(), Matchers.nullValue());

        // Use reflection to set the private 'ref' field to a known value.
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        String expectedRef = "myAppender";
        refField.set(model, expectedRef);

        // Verify that getRef() returns the value we injected.
        assertThat("getRef() should return the value set via reflection",
                model.getRef(), Matchers.is(expectedRef));
    }
}
