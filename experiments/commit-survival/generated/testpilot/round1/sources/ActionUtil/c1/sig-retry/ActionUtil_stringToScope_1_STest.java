package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ActionUtil_stringToScope_1_STest {

    @Test
    public void testStringToScope() {
        // null input should default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));

        // empty or whitespace‑only strings should also default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("   "));

        // case‑insensitive matching for each valid scope
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LoCaL"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));

        // an unknown scope string should also default to LOCAL (no exception is thrown)
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("invalidScope"));
    }
}
