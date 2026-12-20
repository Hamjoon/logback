package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#getScopeStr()}.
 *
 * The test verifies the default (null) value and that the method
 * correctly returns the value of the private scope field after it
 * has been set via reflection.  The exact name of the private field
 * may differ between Logback versions, so the test tries a few
 * plausible names before failing.
 */
public class InsertFromJNDIModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – the scope should be null by default.
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Scope should be null when not set", model.getScopeStr());

        // Locate the private field that actually stores the scope value.
        // Different Logback releases have used different names (e.g. "scope",
        // "scopeStr", "scopeString").  We try each in turn.
        Field scopeField = null;
        String[] possibleNames = {"scope", "scopeStr", "scopeString"};
        for (String name : possibleNames) {
            try {
                scopeField = InsertFromJNDIModel.class.getDeclaredField(name);
                break; // found it
            } catch (NoSuchFieldException ignored) {
                // try the next candidate
            }
        }

        assertNotNull(
            "Unable to locate the private scope field in InsertFromJNDIModel. " +
            "Tried names: scope, scopeStr, scopeString.", scopeField);

        scopeField.setAccessible(true);
        String expectedScope = "java:comp/env";
        scopeField.set(model, expectedScope);

        // Verify that getScopeStr() now returns the value we injected.
        assertEquals(
            "Scope string should match the value set via reflection",
            expectedScope,
            model.getScopeStr()
        );
    }
}
