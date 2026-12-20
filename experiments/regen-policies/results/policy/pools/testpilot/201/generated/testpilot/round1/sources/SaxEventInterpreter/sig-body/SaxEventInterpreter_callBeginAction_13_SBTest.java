package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreter_callBeginAction_13_SBTest {

    @Test
    public void testCallBeginAction() throws Exception {
        // -----------------------------------------------------------------
        // Set up interpreter with a real Context, InterpretationContext and
        // ElementPath.  All fields that are package‑private in SaxEventInterpreter
        // are injected via reflection.
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(context);                     // ContextAwareImpl API

        // interpretationContext
        InterpretationContext ic = new InterpretationContext(context);
        Field icField = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        icField.set(interpreter, ic);

        // elementPath
        ElementPath ep = new ElementPath();
        Field epField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        epField.set(interpreter, ep);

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
        StatusManager sm = interpreter.getStatusManager();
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
