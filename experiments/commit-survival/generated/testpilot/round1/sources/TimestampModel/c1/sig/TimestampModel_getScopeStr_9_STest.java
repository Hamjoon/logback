package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() {
        // Create a fresh instance – the default scope should be null (or empty depending on implementation)
        TimestampModel model = new TimestampModel();
        assertNull("Default scope should be null", model.getScopeStr());

        // Set a specific scope and verify that the getter returns the same value
        String firstScope = "relative";
        model.setScopeStr(firstScope);
        assertEquals("Scope should be set to the first value", firstScope, model.getScopeStr());

        // Change the scope to a different value and verify again
        String secondScope = "absolute";
        model.setScopeStr(secondScope);
        assertThat("Scope should be updated to the second value", model.getScopeStr(), Matchers.is(secondScope));
    }
}
