package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SDTest {

    @Test
    public void testStringToScope() {
        // null and empty strings should default to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));

        // case‑insensitive matching for known scopes
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // unknown values should fall back to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("fooBar"));
    }
}
