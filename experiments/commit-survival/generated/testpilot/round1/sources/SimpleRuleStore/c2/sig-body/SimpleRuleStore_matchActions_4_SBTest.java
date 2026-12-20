package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#matchActions(ElementPath)}.
 */
public class SimpleRuleStore_matchActions_4_SBTest {

    @Test
    public void testMatchActions() {
        // --------------------------------------------------------------------
        // Scenario 1 – the first internal lookup succeeds.
        // --------------------------------------------------------------------
        SimpleRuleStore store = Mockito.spy(new SimpleRuleStore());

        ElementPath path1 = new ElementPath();
        path1.addElement("first");

        Supplier<Action> supplier1 = () -> Mockito.mock(Action.class);
        // internalMatchAction returns a non‑null supplier for the exact path
        Mockito.doReturn(supplier1).when(store).internalMatchAction(path1);

        Supplier<Action> result1 = store.matchActions(path1);
        assertSame("When the first lookup succeeds the same supplier must be returned",
                supplier1, result1);
        // internalMatchAction must be called exactly once for the original path
        Mockito.verify(store, Mockito.times(1)).internalMatchAction(path1);

        // --------------------------------------------------------------------
        // Scenario 2 – the first lookup fails, the cleaned path matches.
        // --------------------------------------------------------------------
        ElementPath original = new ElementPath();
        original.addElement("transparent");
        original.addElement("child");

        ElementPath cleaned = new ElementPath();
        cleaned.addElement("child"); // assume "transparent" is a transparent part

        Supplier<Action> supplier2 = () -> Mockito.mock(Action.class);
        // first lookup returns null
        Mockito.doReturn(null).when(store).internalMatchAction(original);
        // removeTransparentPathParts returns the cleaned path
        Mockito.doReturn(cleaned).when(store).removeTransparentPathParts(original);
        // second lookup (with cleaned path) returns a supplier
        Mockito.doReturn(supplier2).when(store).internalMatchAction(cleaned);

        Supplier<Action> result2 = store.matchActions(original);
        assertSame("When the first lookup fails the cleaned‑path lookup must be used",
                supplier2, result2);

        // verify the auxiliary calls
        Mockito.verify(store, Mockito.times(1)).removeTransparentPathParts(original);
        Mockito.verify(store, Mockito.times(1)).internalMatchAction(cleaned);
    }
}
