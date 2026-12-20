package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#getScopeStr()}.
 */
public class InsertFromJNDIModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // create an instance (assumes a no‑arg constructor is available)
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // -----------------------------------------------------------------
        // 1) Verify that the default value (when the field is not set) is null
        // -----------------------------------------------------------------
        assertThat("Default scopeStr should be null", model.getScopeStr(), Matchers.nullValue());

        // -----------------------------------------------------------------
        // 2) Set the private field via reflection and verify the getter returns it
        // -----------------------------------------------------------------
        String expected = "myScope";
        Field scopeStrField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        scopeStrField.set(model, expected);

        assertEquals("Getter should return the value set via reflection", expected, model.getScopeStr());

        // -----------------------------------------------------------------
        // 3) Set the field to another value (including null) and verify again
        // -----------------------------------------------------------------
        scopeStrField.set(model, null);
        assertThat("Getter should return null after field is cleared", model.getScopeStr(), Matchers.nullValue());
    }
}
