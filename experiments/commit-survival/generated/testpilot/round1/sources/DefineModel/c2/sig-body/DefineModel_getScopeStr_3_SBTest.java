package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#getScopeStr()}.
 */
public class DefineModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // 1. Verify the default value (should be null)
        DefineModel defaultModel = new DefineModel();
        assertThat("Default scopeStr should be null", defaultModel.getScopeStr(), nullValue());

        // 2. Set the private field via reflection and verify the getter returns the same value
        DefineModel model = new DefineModel();
        String expectedScope = "myScope";

        // Use reflection to set the private 'scopeStr' field
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(model, expectedScope);

        // Assert that getScopeStr returns the value we injected
        assertThat("getScopeStr should return the value set via reflection",
                model.getScopeStr(), equalTo(expectedScope));
    }
}
