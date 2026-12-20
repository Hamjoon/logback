package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_STest {

    @Test
    public void testGetCopyOfElementPath() {
        // -----------------------------------------------------------------
        // Arrange – create a minimal interpreter whose internal ElementPath
        // contains two elements: "root" and "child".
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // a simple RuleStore implementation required by the constructor
        RuleStore ruleStore = new SimpleRuleStore();

        // initialise the element path with the two elements we want to test
        ElementPath initialPath = new ElementPath();
        initialPath.add("root");
        initialPath.add("child");

        // the interpreter also expects a list of SaxEvents; an empty list is fine
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, initialPath, eventList);

        // -----------------------------------------------------------------
        // Act – obtain a copy of the current element path.
        // -----------------------------------------------------------------
        ElementPath copy1 = interpreter.getCopyOfElementPath();

        // -----------------------------------------------------------------
        // Assert – the copy reflects the interpreter's state.
        // -----------------------------------------------------------------
        assertNotNull("Copy of element path must not be null", copy1);
        assertEquals("Element path should contain two elements", 2, copy1.size());
        assertEquals("First element should be 'root'", "root", copy1.get(0));
        assertEquals("Second element should be 'child'", "child", copy1.get(1));

        // -----------------------------------------------------------------
        // Mutate the returned copy and verify that the interpreter's internal
        // state is *not* affected (i.e. the copy is independent).
        // -----------------------------------------------------------------
        // ElementPath does not expose a generic remove(int) method; it provides
        // a pop() operation that removes the last element.
        copy1.pop(); // removes "child" from the copy

        // Obtain a fresh copy from the interpreter.
        ElementPath copy2 = interpreter.getCopyOfElementPath();

        // The interpreter must still report both elements.
        assertEquals("After mutating the first copy, interpreter should still have two elements",
                2, copy2.size());
        assertEquals("First element should still be 'root'", "root", copy2.get(0));
        assertEquals("Second element should still be 'child'", "child", copy2.get(1));
    }
}
