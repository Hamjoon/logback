package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 tests for {@link AppenderModel}.
 *
 * The tests cover:
 *  • All public methods inherited by AppenderModel.
 *  • Edge‑cases such as null values and adding null sub‑models.
 *  • The protected {@code makeNewInstance()} factory method.
 *  • Equality, hashCode and toString contracts.
 */
public class AppenderModelTest {

    /* ------------------------------------------------------------
     *  Basic getter / setter tests
     * ------------------------------------------------------------ */

    @Test
    public void testNameGetterSetter() {
        AppenderModel am = new AppenderModel();
        assertNull("Initial name should be null", am.getName());

        am.setName("myAppender");
        assertEquals("myAppender", am.getName());

        // edge case: set to null
        am.setName(null);
        assertNull(am.getName());
    }

    @Test
    public void testClassNameGetterSetter() {
        AppenderModel am = new AppenderModel();
        assertNull(am.getClassName());

        am.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", am.getClassName());

        // edge case: set to null
        am.setClassName(null);
        assertNull(am.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        AppenderModel am = new AppenderModel();
        assertNull(am.getTag());

        am.setTag("appenderTag");
        assertEquals("appenderTag", am.getTag());

        // edge case: set to null
        am.setTag(null);
        assertNull(am.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        AppenderModel am = new AppenderModel();
        // default line number is 0 (int default)
        assertEquals(0, am.getLineNumber());

        am.setLineNumber(42);
        assertEquals(42, am.getLineNumber());

        // edge case: negative line number (allowed by the API)
        am.setLineNumber(-5);
        assertEquals(-5, am.getLineNumber());
    }

    /* ------------------------------------------------------------
     *  Sub‑model handling tests
     * ------------------------------------------------------------ */

    @Test
    public void testAddAndRetrieveSubModels() {
        AppenderModel parent = new AppenderModel();
        Model child1 = new Model(); // direct concrete Model instance
        Model child2 = new Model();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertSame(child1, subs.get(0));
        assertSame(child2, subs.get(1));
    }

    @Test
    public void testAddNullSubModel() {
        AppenderModel parent = new AppenderModel();

        // Adding null should not throw; the list will contain a null entry.
        parent.addSubModel(null);
        List<Model> subs = parent.getSubModels();

        assertEquals(1, subs.size());
        assertNull(subs.get(0));
    }

    /* ------------------------------------------------------------
     *  Skipped / Handled flag tests
     * ------------------------------------------------------------ */

    @Test
    public void testSkipAndHandledFlags() {
        AppenderModel am = new AppenderModel();

        // Initially not skipped and not handled
        assertFalse(am.isSkipped());
        assertFalse(am.isHandled());
        assertTrue(am.isUnhandled());

        am.markAsSkipped();
        assertTrue(am.isSkipped());
        // Skipping does not automatically mark as handled
        assertFalse(am.isHandled());

        am.markAsHandled();
        assertTrue(am.isHandled());
        assertFalse(am.isUnhandled());

        // deepMarkAsSkipped should also set skipped flag
        am = new AppenderModel(); // reset
        am.deepMarkAsSkipped();
        assertTrue(am.isSkipped());
    }

    /* ------------------------------------------------------------
     *  makeNewInstance() protected factory method
     * ------------------------------------------------------------ */

    @Test
    public void testMakeNewInstanceCreatesDistinctAppenderModel() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be of type AppenderModel",
                copy instanceof AppenderModel);
    }

    /* ------------------------------------------------------------
     *  Equality, hashCode and toString contracts
     * ------------------------------------------------------------ */

    @Test
    public void testEqualsAndHashCodeReflexiveAndConsistent() {
        AppenderModel a1 = new AppenderModel();
        AppenderModel a2 = new AppenderModel();

        // Reflexive
        assertTrue(a1.equals(a1));

        // Two default instances should be equal
        assertTrue(a1.equals(a2));
        assertTrue(a2.equals(a1));

        // Hash codes must match for equal objects
        assertEquals(a1.hashCode(), a2.hashCode());

        // Change a field – equality must break
        a2.setName("different");
        assertFalse(a1.equals(a2));
        assertFalse(a2.equals(a1));
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        AppenderModel am = new AppenderModel();
        String str = am.toString();

        assertNotNull("toString should never return null", str);
        // The default implementation of Model.toString() includes the class name
        assertThat(str, containsString(AppenderModel.class.getSimpleName()));
    }
}
