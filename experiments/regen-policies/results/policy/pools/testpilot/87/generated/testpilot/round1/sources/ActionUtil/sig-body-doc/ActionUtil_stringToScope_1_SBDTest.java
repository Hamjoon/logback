package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBDTest {

    @Test
    public void testStringToScope() {
        // exact matches
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));

        // case‑insensitivity
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // unknown strings fall back to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("foo"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));

        // null input also falls back to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }
}
