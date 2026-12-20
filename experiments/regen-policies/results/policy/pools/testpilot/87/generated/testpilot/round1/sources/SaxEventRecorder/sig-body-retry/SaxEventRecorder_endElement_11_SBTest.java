package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_11_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // -----------------------------------------------------------------
        // Setup a recorder with a dummy context so that internal structures are
        // initialised.
        // -----------------------------------------------------------------
        // SaxEventRecorder now requires a Context (or Context + ElementPath) in its
        // constructor.  We supply a simple ContextBase instance.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // -----------------------------------------------------------------
        // Access the private fields that hold the recorded events and the
        // element path.  They are package‑private in the original source, but
        // we treat them as private to keep the test robust against future
        // refactorings.
        // -----------------------------------------------------------------
        Field saxEventListField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        saxEventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> saxEventList = (List<Object>) saxEventListField.get(recorder);

        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath elementPath = (ElementPath) elementPathField.get(recorder);

        // -----------------------------------------------------------------
        // 1) Normal case – the tag is *not* ignored.  The element path should
        //    be popped after the endElement call.
        // -----------------------------------------------------------------
        elementPath.push("parent");                     // depth = 1
        recorder.endElement("", "child", "child");      // invoke method under test

        // Verify that an EndEvent has been added.
        assertEquals("Exactly one event should have been recorded", 1, saxEventList.size());
        Object firstEvent = saxEventList.get(0);
        assertTrue("Recorded event must be an EndEvent",
                firstEvent.getClass().getSimpleName().endsWith("EndEvent"));

        // Verify that the element path has been popped (depth back to 0).
        Method getDepth = ElementPath.class.getMethod("getDepth");
        int depthAfterPop = (int) getDepth.invoke(elementPath);
        assertEquals("ElementPath should be popped for a non‑ignored tag", 0, depthAfterPop);

        // -----------------------------------------------------------------
        // 2) Ignored tag – Logback ignores the tag "configuration".  In this
        //    case the element path must *not* be popped.
        // -----------------------------------------------------------------
        elementPath.push("configuration");             // depth = 1 again
        recorder.endElement("", "configuration", "configuration");

        // Two events should now be present.
        assertEquals("Two events should have been recorded", 2, saxEventList.size());
        Object secondEvent = saxEventList.get(1);
        assertTrue("Second recorded event must also be an EndEvent",
                secondEvent.getClass().getSimpleName().endsWith("EndEvent"));

        // Depth must remain unchanged because the tag is ignored.
        int depthAfterIgnore = (int) getDepth.invoke(elementPath);
        assertEquals("ElementPath must NOT be popped for an ignored tag", 1, depthAfterIgnore);
    }
}
