package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link TimestampModel#getScopeStr()}.
 *
 * The original test failed because the private field was incorrectly named
 * {@code "scope"} – the actual field in {@code TimestampModel} is {@code "scopeStr"}.
 * The test now accesses the correct field via reflection and verifies the
 * getter behaviour.
 */
public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – no scope has been set yet.
        TimestampModel model = new TimestampModel();

        // The default value should be null (no scope defined).
        assertThat("Default scope should be null", model.getScopeStr(), Matchers.nullValue());

        // Access the private 'scopeStr' field via reflection so we can inject test values
        // without relying on a public setter (the model may not expose one).
        Field scopeField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);

        // Set the scope to "absolute" and verify the getter returns the same string.
        scopeField.set(model, "absolute");
        assertThat("Scope should be 'absolute' after reflective set",
                model.getScopeStr(),
                Matchers.is("absolute"));

        // Change the scope to "relative" and verify again.
        scopeField.set(model, "relative");
        assertThat("Scope should be 'relative' after reflective set",
                model.getScopeStr(),
                Matchers.is("relative"));
    }
}
