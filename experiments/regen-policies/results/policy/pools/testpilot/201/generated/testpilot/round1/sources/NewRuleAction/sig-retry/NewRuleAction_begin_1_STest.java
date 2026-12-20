package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit test for {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 *
 * <p>This test has been adapted to the current Logback API:
 * <ul>
 *   <li>Uses {@link InterpretationContext} directly and creates a real {@link SaxEventInterpretationContext}
 *       instead of mocking a non‑existent {@code getInterpretationContext()} method.</li>
 *   <li>Captures the {@link Supplier} passed to {@link RuleStore#addRule(ElementSelector, Supplier)} and
 *       obtains the actual {@link Action} instance from it.</li>
 *   <li>Retrieves the selector pattern via reflection because {@code ElementSelector#getElementPath()}
 *       is no longer public in the version under test.</li>
 *   <li>Imports the concrete {@link ActionBase} class required for the dummy action.</li>
 * </ul>
 */
public class NewRuleAction_begin_1_STest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX Attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn("myTestPattern");
        Mockito.when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // mock the RuleStore and the surrounding InterpretationContext
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // create a real SaxEventInterpretationContext that wraps the mocked InterpretationContext
        SaxEventInterpretationContext saxEc = new SaxEventInterpretationContext(ic);

        // ----- act -----------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.begin(saxEc, "newRule", attrs);

        // ----- assert ---------------------------------------------------------
        // 1. Verify that the internal fields have been set (via reflection)
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("myTestPattern", patternField.get(action));

        java.lang.reflect.Field classField = NewRuleAction.class.getDeclaredField("actionClass");
        classField.setAccessible(true);
        assertEquals(DummyAction.class.getName(), classField.get(action));

        // 2. Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass((Class) Supplier.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        // 3. Verify the selector contains the expected pattern (using reflection because the getter may be non‑public)
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertNotNull(capturedSelector);
        java.lang.reflect.Field pathField = ElementSelector.class.getDeclaredField("elementPath");
        pathField.setAccessible(true);
        String capturedPattern = (String) pathField.get(capturedSelector);
        assertThat(capturedPattern, is("myTestPattern"));

        // 4. Verify the instantiated action is of the expected type
        Supplier<Action> actionSupplier = supplierCaptor.getValue();
        assertNotNull(actionSupplier);
        Action instantiatedAction = actionSupplier.get();
        assertNotNull(instantiatedAction);
        assertThat(instantiatedAction, instanceOf(DummyAction.class));
    }

    /**
     * A minimal {@link Action} implementation used solely for the purpose of this test.
     */
    public static class DummyAction extends ActionBase {
        @Override
        public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec) {
            // no‑op
        }
    }
}
