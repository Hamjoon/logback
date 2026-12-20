package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.Supplier;
import java.util.List;
import java.util.ArrayList;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Test that {@link SaxEventInterpreter#setImplicitActionSupplier(java.util.function.Supplier)}
 * correctly influences the action used for elements without an explicit mapping.
 */
public class SaxEventInterpreter_setImplicitActionSupplier_11_SBTest {

    @Test
    public void testSetImplicitActionSupplier() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a minimal Logback context.
        Context context = new ContextBase();

        // Instantiate the interpreter with the required constructor arguments.
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> saxEventList = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, saxEventList);

        // Prepare a mock Action that will be supplied implicitly.
        Action mockAction = Mockito.mock(Action.class);

        // Supplier that always returns the same mock Action.
        Supplier<Action> supplier = () -> mockAction;

        // Install the supplier into the interpreter.
        interpreter.setImplicitActionSupplier(supplier);

        // Empty attribute list for the start element.
        Attributes emptyAttrs = new AttributesImpl();

        // ----- Act -----------------------------------------------------------
        // Feed a start event for an element that has no explicit Action mapping.
        interpreter.startElement("", "", "unknownElement", emptyAttrs);

        // Feed the corresponding end event to trigger the Action's end() call.
        interpreter.endElement("", "", "unknownElement");

        // ----- Assert --------------------------------------------------------
        // Verify that the mock Action's begin() method was invoked exactly once
        // with the expected element name and attribute set.
        Mockito.verify(mockAction, Mockito.times(1))
                .begin(Mockito.any(), Mockito.eq("unknownElement"), Mockito.eq(emptyAttrs));

        // Verify that the mock Action's end() method was invoked exactly once.
        Mockito.verify(mockAction, Mockito.times(1))
                .end(Mockito.any(), Mockito.eq("unknownElement"));
    }
}
