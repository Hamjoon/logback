package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_STest {

    @Test
    public void testStringToScope() {
        // null and empty strings should default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("   "));

        // exact matches (case‑insensitive) for each defined scope
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));

        // leading/trailing whitespace is **not** trimmed by the current implementation,
        // therefore such inputs fall back to the default (LOCAL)
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("  context  "));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("\tSYSTEM\n"));

        // unknown values should fall back to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("fooBar"));
    }
}
