package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link TimestampModel#getScopeStr()}.
 */
public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() {
        // Create a fresh instance – the default scope should be unset.
        TimestampModel model = new TimestampModel();
        assertNull("When no scope is set, getScopeStr() should return null",
                model.getScopeStr());

        // Obtain the first enum constant of the inner Scope enum.
        TimestampModel.Scope[] scopes = TimestampModel.Scope.values();
        assertTrue("TimestampModel.Scope enum should contain at least one constant", scopes.length > 0);
        String firstScopeName = scopes[0].name();

        // Set the scope using the public setter.
        model.setScope(firstScopeName);

        // Now getScopeStr() should reflect the value that was set.
        String scopeStr = model.getScopeStr();
        assertNotNull("After setting a scope, getScopeStr() must not return null", scopeStr);
        assertEquals("The returned scope string should match the value set via setScope()",
                firstScopeName, scopeStr);
    }
}
