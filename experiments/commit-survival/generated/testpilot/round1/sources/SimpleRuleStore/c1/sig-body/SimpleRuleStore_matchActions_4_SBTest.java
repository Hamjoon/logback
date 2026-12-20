package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_matchActions_4_SBTest {

    @Test
    public void testMatchActions() {
        // Mocks for the element paths
        ElementPath originalPath = Mockito.mock(ElementPath.class);
        ElementPath cleanedPath = Mockito.mock(ElementPath.class);

        // Mock action and its supplier
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> actionSupplier = () -> mockAction;

        // Spy a real SimpleRuleStore so we can stub its protected methods
        SimpleRuleStore ruleStore = Mockito.spy(new SimpleRuleStore());

        // Stub removeTransparentPathParts to return the cleaned path
        Mockito.doReturn(cleanedPath).when(ruleStore).removeTransparentPathParts(originalPath);

        // First internal match returns null (simulating no direct match)
        Mockito.doReturn(null).when(ruleStore).internalMatchAction(originalPath);
        // Second internal match (after cleaning) returns the supplier
        Mockito.doReturn(actionSupplier).when(ruleStore).internalMatchAction(cleanedPath);

        // Invoke the method under test
        Supplier<Action> resultSupplier = ruleStore.matchActions(originalPath);

        // Verify that the supplier is the one we stubbed
        assertNotNull("Resulting supplier should not be null", resultSupplier);
        assertSame("The supplier returned should be the one from the cleaned path match",
                actionSupplier, resultSupplier);
        assertSame("The action supplied should be the mock action",
                mockAction, resultSupplier.get());

        // Verify the interaction order
        Mockito.verify(ruleStore).internalMatchAction(originalPath);
        Mockito.verify(ruleStore).removeTransparentPathParts(originalPath);
        Mockito.verify(ruleStore).internalMatchAction(cleanedPath);
    }
}
