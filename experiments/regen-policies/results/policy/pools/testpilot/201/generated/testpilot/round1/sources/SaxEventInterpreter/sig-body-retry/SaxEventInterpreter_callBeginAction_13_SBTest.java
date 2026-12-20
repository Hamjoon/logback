package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;

/**
 * Fixed test for {@link SaxEventInterpreter#callBeginAction(Action, String, Attributes)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>Wrong import locations for {@code ActionException} and {@code InterpretationContext}.</li>
 *   <li>{@code SaxEventInterpreter} does not have a no‑arg constructor; it requires a {@code Context},
 *       {@code RuleStore}, {@code ElementPath} and a list of {@code SaxEvent}s.</li>
 *   <li>The {@code setContext(...)} and {@code getStatusManager()} methods are not public in the
 *       version of Logback used for the kata, so they must be accessed via the {@code Context}
 *       object.</li>
 * </ul>
 *
 * The test now builds a proper interpreter instance, injects the required package‑private fields
 * via reflection, and verifies that the {@code skip} flag and the generated error statuses are
 * correctly set when an {@code ActionException} or a {@code RuntimeException} is thrown.
 */
public class SaxEventInterpreter_callBeginAction_13_SBTest {

    @Test
    public void testCallBeginAction() throws Exception {
        // -----------------------------------------------------------------
        // Set up interpreter with a real Context, a mock RuleStore,
        // an ElementPath and an empty SaxEvent list.
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Use the public constructor that matches the current Logback API
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, elementPath, emptyEventList);

        // -----------------------------------------------------------------
        // Inject the package‑private fields that are not set by the constructor.
        // -----------------------------------------------------------------
        // interpretationContext
        InterpretationContext ic = new InterpretationContext(context);
        Field icField = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        icField.set(interpreter, ic);

        // elementPath (already set via constructor, but we set it again for clarity)
        Field epField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        epField.set(interpreter, elementPath);

        // skip flag (initially false)
        Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        skipField.setBoolean(interpreter, false);

        // -----------------------------------------------------------------
        // Mock Attributes – its content is irrelevant for this test.
        // -----------------------------------------------------------------
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1) Action that throws ActionException
        // -----------------------------------------------------------------
        Action actionThrowsAE = Mockito.mock(Action.class);
        Mockito.doThrow(new ActionException("action exception"))
               .when(actionThrowsAE).begin(Mockito.any(), Mockito.eq("testTag"), Mockito.eq(attrs));

        interpreter.callBeginAction(actionThrowsAE, "testTag", attrs);

        // verify that skip was set to true
        assertTrue("skip should be true after ActionException", skipField.getBoolean(interpreter));

        // verify that an error status containing the word "ActionException" was added
        StatusManager sm = interpreter.getContext().getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertThat("At least one error status should be present",
                statusList, hasItem(hasProperty("message", containsString("ActionException"))));

        // reset skip for the next scenario
        skipField.setBoolean(interpreter, false);

        // -----------------------------------------------------------------
        // 2) Action that throws RuntimeException
        // -----------------------------------------------------------------
        Action actionThrowsRE = Mockito.mock(Action.class);
        Mockito.doThrow(new RuntimeException("runtime failure"))
               .when(actionThrowsRE).begin(Mockito.any(), Mockito.eq("testTag2"), Mockito.eq(attrs));

        interpreter.callBeginAction(actionThrowsRE, "testTag2", attrs);

        // verify that skip was set to true again
        assertTrue("skip should be true after RuntimeException", skipField.getBoolean(interpreter));

        // verify that an error status containing the word "RuntimeException" was added
        List<Status> statusListAfter = sm.getCopyOfStatusList();
        assertThat("Error status for RuntimeException should be present",
                statusListAfter, hasItem(hasProperty("message", containsString("RuntimeException"))));
    }
}
