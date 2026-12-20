package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /* --------------------------------------------------------------
     *  Basic getter / setter tests (inherited public API)
     * -------------------------------------------------------------- */

    @Test
    public void testNameGetterSetter() {
        AppenderModel am = new AppenderModel();
        // default is null
        assertNull(am.getName());

        am.setName("myAppender");
        assertEquals("myAppender", am.getName());

        // edge: set to null again
        am.setName(null);
        assertNull(am.getName());

        // edge: empty string
        am.setName("");
        assertEquals("", am.getName());
    }

    @Test
    public void testClassNameGetterSetter() {
        AppenderModel am = new AppenderModel();
        assertNull(am.getClassName());

        am.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", am.getClassName());

        // edge: null
        am.setClassName(null);
        assertNull(am.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        AppenderModel am = new AppenderModel();

        // tag defaults to null
        assertNull(am.getTag());
        am.setTag("APPENDER");
        assertEquals("APPENDER", am.getTag());

        // lineNumber defaults to 0 (int default)
        assertEquals(0, am.getLineNumber());

        am.setLineNumber(42);
        assertEquals(42, am.getLineNumber());

        // edge: negative line number (allowed, just stores the value)
        am.setLineNumber(-5);
        assertEquals(-5, am.getLineNumber());

        // edge: very large line number
        am.setLineNumber(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, am.getLineNumber());
    }

    @Test
    public void testBodyTextManipulation() {
        AppenderModel am = new AppenderModel();

        // initially no body text
        assertNull(am.getBodyText());

        am.addText("first");
        assertEquals("first", am.getBodyText());

        am.addText(" second");
        assertEquals("first second", am.getBodyText());

        // edge: null body text should raise NPE (as per Model contract)
        try {
            am.addText(null);
            fail("Expected NullPointerException when adding null body text");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testSubModelOperations() {
        AppenderModel parent = new AppenderModel();
        AppenderModel child = new AppenderModel();

        // initially empty list
        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));

        // edge: adding null should throw NPE
        try {
            parent.addSubModel(null);
            fail("Expected NullPointerException when adding null submodel");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testMarkAsSkippedAndHandled() {
        AppenderModel am = new AppenderModel();

        // default flags
        assertFalse(am.isSkipped());
        assertFalse(am.isHandled());

        am.markAsSkipped();
        assertTrue(am.isSkipped());

        am.markAsHandled();
        assertTrue(am.isHandled());

        // deepMarkAsSkipped should propagate to children
        AppenderModel child = new AppenderModel();
        am.addSubModel(child);
        am.deepMarkAsSkipped();

        assertTrue(am.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------
     *  Equality, hashCode, toString
     * -------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        AppenderModel a1 = new AppenderModel();
        AppenderModel a2 = new AppenderModel();

        // both empty → equal
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // change a field → not equal
        a1.setName("x");
        assertNotEquals(a1, a2);
        a2.setName("x");
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    public void testToStringContainsKeyInfo() {
        AppenderModel am = new AppenderModel();
        am.setName("testAppender");
        String s = am.toString();

        // toString should include class name and the name we set
        assertThat(s, containsString("AppenderModel"));
        assertThat(s, containsString("testAppender"));
    }

    /* --------------------------------------------------------------
     *  Duplicate (deep copy) tests
     * -------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        AppenderModel original = new AppenderModel();
        original.setName("orig");
        original.setClassName("Class");
        original.setTag("TAG");
        original.setLineNumber(10);
        original.addText("body");

        AppenderModel copy = (AppenderModel) Model.duplicate(original);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());

        // confirm deep copy of sub‑models
        AppenderModel child = new AppenderModel();
        child.setName("child");
        original.addSubModel(child);

        AppenderModel copyWithChild = (AppenderModel) Model.duplicate(original);
        assertEquals(1, copyWithChild.getSubModels().size());
        Model copiedChild = copyWithChild.getSubModels().get(0);
        assertNotSame(child, copiedChild);
        assertEquals(child, copiedChild);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullArgument() {
        // According to Model.duplicate contract, passing null should NPE
        Model.duplicate(null);
    }

    /* --------------------------------------------------------------
     *  Protected makeNewInstance() – exercised via reflection
     * -------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        AppenderModel am = new AppenderModel();
        java.lang.reflect.Method m = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInst = m.invoke(am);
        assertTrue(newInst instanceof AppenderModel);
        assertNotSame(am, newInst);
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks for Model API used through AppenderModel
     * -------------------------------------------------------------- */

    @Test
    public void testIdStringIsStable() {
        AppenderModel am = new AppenderModel();
        String id1 = am.idString();
        am.setName("a");
        String id2 = am.idString();
        // idString may incorporate the name; it should change when name changes
        assertNotEquals(id1, id2);
    }
}
