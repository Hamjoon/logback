package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – no scope has been set yet.
        TimestampModel model = new TimestampModel();

        // The default value should be null (no scope defined).
        assertThat("Default scope should be null", model.getScopeStr(), Matchers.nullValue());

        // Access the private 'scope' field via reflection so we can inject test values
        // without relying on a public setter (the model may not expose one).
        Field scopeField = TimestampModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);

        // Set the scope to "absolute" and verify the getter returns the same string.
        scopeField.set(model, "absolute");
        assertThat("Scope should be 'absolute' after reflective set", model.getScopeStr(),
                Matchers.is("absolute"));

        // Change the scope to "relative" and verify again.
        scopeField.set(model, "relative");
        assertThat("Scope should be 'relative' after reflective set", model.getScopeStr(),
                Matchers.is("relative"));
    }
}
