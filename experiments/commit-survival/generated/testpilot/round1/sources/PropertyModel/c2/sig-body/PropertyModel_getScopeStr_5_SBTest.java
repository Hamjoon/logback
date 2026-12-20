package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class PropertyModel_getScopeStr_5_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – the default constructor is expected to exist.
        PropertyModel model = new PropertyModel();

        // By default the internal field should be null.
        assertThat("Default scopeStr should be null", model.getScopeStr(), Matchers.nullValue());

        // Use reflection to inject a known value into the private field 'scopeStr'.
        Field scopeField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        String expectedScope = "session";
        scopeField.set(model, expectedScope);

        // Verify that getScopeStr() returns the value we injected.
        assertThat("getScopeStr should return the injected value", model.getScopeStr(),
                Matchers.is(expectedScope));
    }
}
