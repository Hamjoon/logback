package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertSame;

public class SaxEventInterpreter_getApplicableAction_12_SBTest {

    @Test
    public void testGetApplicableAction() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock collaborators
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> implicitActionSupplier = Mockito.mock(Supplier.class);
        Context context = Mockito.mock(Context.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Mock element paths (no need for real ElementPath implementation)
        ElementPath matchingPath = Mockito.mock(ElementPath.class);
        ElementPath nonMatchingPath = Mockito.mock(ElementPath.class);

        // Explicit action supplied by ruleStore
        Action explicitAction = new NOPAction();
        Supplier<Action> explicitSupplier = () -> explicitAction;

        // Implicit action supplied by implicitActionSupplier
        Action implicitAction = new NOPAction();
        Mockito.when(implicitActionSupplier.get()).thenReturn(implicitAction);

        // Configure ruleStore behaviour
        Mockito.when(ruleStore.matchActions(matchingPath)).thenReturn(explicitSupplier);
        Mockito.when(ruleStore.matchActions(nonMatchingPath)).thenReturn(null);

        // The constructor of SaxEventInterpreter expects (Context, RuleStore, ElementPath, List<SaxEvent>)
        // We can pass a dummy ElementPath and an empty list for the events.
        ElementPath dummyPath = new ElementPath();               // not used in this test
        List<SaxEvent> emptyEvents = Collections.emptyList();   // not used in this test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, dummyPath, emptyEvents);

        // The implicitActionSupplier is a private field; inject it via reflection.
        java.lang.reflect.Field implicitSupplierField = SaxEventInterpreter.class
                .getDeclaredField("implicitActionSupplier");
        implicitSupplierField.setAccessible(true);
        implicitSupplierField.set(interpreter, implicitActionSupplier);

        // ----- Act & Assert ---------------------------------------------------
        // 1. When ruleStore matches, the explicit action should be returned
        Action resultExplicit = interpreter.getApplicableAction(matchingPath, attrs);
        assertSame("The returned action should be the explicit one from ruleStore",
                explicitAction, resultExplicit);
        // verify that the context was set on the explicit action
        assertThat(resultExplicit.getContext(), sameInstance(context));

        // 2. When ruleStore does not match, the implicit action should be used
        Action resultImplicit = interpreter.getApplicableAction(nonMatchingPath, attrs);
        assertSame("The returned action should be the implicit one",
                implicitAction, resultImplicit);
        // verify that the context was set on the implicit action
        assertThat(resultImplicit.getContext(), sameInstance(context));

        // Verify interactions
        Mockito.verify(ruleStore).matchActions(matchingPath);
        Mockito.verify(ruleStore).matchActions(nonMatchingPath);
        Mockito.verify(implicitActionSupplier).get();
    }
}
