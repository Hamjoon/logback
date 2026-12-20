package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Model}.
 * Covers:
 *  – basic getters / setters,
 *  – text handling,
 *  – sub‑model handling,
 *  – flag manipulation,
 *  – id string generation,
 *  – deep duplication,
 *  – equality / hashCode,
 *  – reset for reuse,
 *  – toString format,
 *  – edge‑case scenarios.
 */
public class ModelTest {

    /* --------------------------------------------------------------------- */
    /*  Public method list (extracted from Model)                           */
    /* --------------------------------------------------------------------- */
    // void markAsSkipped()
    // void deepMarkAsSkipped()
    // boolean isSkipped()
    // boolean isUnhandled()
    // boolean isHandled()
    // void markAsHandled()
    // String getTag()
    // void setTag(String tag)
    // int getLineNumber()
    // void setLineNumber(int lineNumber)
    // List<Model> getSubModels()
    // void addSubModel(Model m)
    // String getBodyText()
    // void addText(String bodytext)
    // String idString()
    // static Model duplicate(Model that)
    // int hashCode()
    // boolean equals(Object obj)
    // String toString()

    /* --------------------------------------------------------------------- */
    /*  Basic getter / setter tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        Model m = new Model();
        assertNull("Default tag should be null", m.getTag());

        m.setTag("configuration");
        assertEquals("Tag should be set correctly", "configuration", m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        Model m = new Model();
        assertEquals("Default line number should be 0", 0, m.getLineNumber());

        m.setLineNumber(42);
        assertEquals("Line number should be set correctly", 42, m.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  Text handling tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddTextWhenBodyTextIsNull() {
        Model m = new Model();
        assertNull("Initial bodyText should be null", m.getBodyText());

        m.addText("first");
        assertEquals("BodyText should be initialised with first text", "first", m.getBodyText());
    }

    @Test
    public void testAddTextWhenBodyTextIsNotNull() {
        Model m = new Model();
        m.addText("first");
        m.addText("second");
        assertEquals("BodyText should be concatenated", "firstsecond", m.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  Sub‑model handling tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModel() {
        Model parent = new Model();
        Model child = new Model();
        child.setTag("child");

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertEquals("Sub‑model list size should be 1", 1, subs.size());
        assertSame("Returned sub‑model should be the same instance added", child, subs.get(0));
    }

    @Test
    public void testAddNullSubModel() {
        Model parent = new Model();
        parent.addSubModel(null);
        assertEquals("List should contain the null element", 1, parent.getSubModels().size());
        assertNull("The stored sub‑model should be null", parent.getSubModels().get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  Flag manipulation tests                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        Model m = new Model();
        assertFalse("Initially not skipped", m.isSkipped());

        m.markAsSkipped();
        assertTrue("After markAsSkipped() should be skipped", m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        Model grandChild = new Model();

        child1.addSubModel(grandChild);
        root.addSubModel(child1);
        root.addSubModel(child2);

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        Model m = new Model();
        assertTrue("Initially unhandled", m.isUnhandled());
        assertFalse("Initially not handled", m.isHandled());

        m.markAsHandled();
        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    /* --------------------------------------------------------------------- */
    /*  idString generation tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIdStringWithTagAndLineNumber() {
        Model m = new Model();
        m.setTag("logger");
        m.setLineNumber(7);
        assertEquals("Id string should reflect tag and line", "<logger> at line 7", m.idString());
    }

    @Test
    public void testIdStringWhenTagIsNull() {
        Model m = new Model();
        m.setLineNumber(10);
        assertEquals("Id string should handle null tag", "<null> at line 10", m.idString());
    }

    /* --------------------------------------------------------------------- */
    /*  Duplicate (deep copy) tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("root");
        original.setLineNumber(1);
        original.addText("rootText");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(2);
        child.addText("childText");

        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // Verify top‑level fields are equal but not the same instance
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertNotSame("Duplicate should be a different instance", original, copy);

        // Verify sub‑model is also duplicated
        assertEquals(1, copy.getSubModels().size());
        Model copiedChild = copy.getSubModels().get(0);
        assertEquals(child.getTag(), copiedChild.getTag());
        assertEquals(child.getLineNumber(), copiedChild.getLineNumber());
        assertEquals(child.getBodyText(), copiedChild.getBodyText());
        assertNotSame("Sub‑model should be a new instance", child, copiedChild);

        // Mutate original and ensure copy does not change (deep copy assurance)
        original.setTag("modified");
        original.addText("more");
        child.setTag("modifiedChild");
        assertNotEquals("Changing original tag must not affect copy", original.getTag(), copy.getTag());
        assertNotEquals("Changing original bodyText must not affect copy", original.getBodyText(), copy.getBodyText());
        assertNotEquals("Changing child tag must not affect copied child", child.getTag(), copiedChild.getTag());
    }

    @Test
    public void testDuplicateWithEmptyAndNullFields() {
        Model empty = new Model(); // all defaults (nulls, 0, empty sub list)
        Model dup = Model.duplicate(empty);

        assertNull("Tag should remain null", dup.getTag());
        assertNull("BodyText should remain null", dup.getBodyText());
        assertEquals("Line number should be 0", 0, dup.getLineNumber());
        assertTrue("Sub‑model list should be empty", dup.getSubModels().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Equality and hashCode tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodePositive() {
        Model a = new Model();
        a.setTag("A");
        a.setLineNumber(5);
        a.addText("text");

        Model b = new Model();
        b.setTag("A");
        b.setLineNumber(5);
        b.addText("text");

        assertEquals("Objects with same state should be equal", a, b);
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsNegativeDifferentTag() {
        Model a = new Model();
        a.setTag("A");
        Model b = new Model();
        b.setTag("B");
        assertNotEquals("Different tags make objects unequal", a, b);
    }

    @Test
    public void testEqualsNegativeDifferentSubModels() {
        Model parentA = new Model();
        Model childA = new Model();
        childA.setTag("child");
        parentA.addSubModel(childA);

        Model parentB = new Model(); // no sub‑models

        assertNotEquals("Different sub‑model structures make objects unequal", parentA, parentB);
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        Model m = new Model();
        assertNotEquals("Model should not be equal to null", null, m);
        assertNotEquals("Model should not be equal to an unrelated class", "string", m);
    }

    /* --------------------------------------------------------------------- */
    /*  resetForReuse recursive test                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testResetForReuseClearsFlagsRecursively() {
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        root.addSubModel(child);
        child.addSubModel(grandChild);

        // set flags
        root.markAsHandled();
        child.markAsSkipped();
        grandChild.markAsHandled();

        // invoke reset
        root.resetForReuse();

        assertFalse("Root handled flag should be cleared", root.isHandled());
        assertFalse("Root skipped flag should be cleared", root.isSkipped());

        assertFalse("Child handled flag should be cleared", child.isHandled());
        assertFalse("Child skipped flag should be cleared", child.isSkipped());

        assertFalse("Grand‑child handled flag should be cleared", grandChild.isHandled());
        assertFalse("Grand‑child skipped flag should be cleared", grandChild.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  toString format test                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsAllRelevantInfo() {
        Model m = new Model();
        m.setTag("testTag");
        m.addText("body");
        String s = m.toString();

        assertThat(s, allOf(
                containsString("Model [tag=testTag"),
                containsString("bodyText=body"),
                containsString("id=") // hash code part
        ));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional edge‑case: addText with empty string and large concatenation */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddTextWithEmptyStringAndLargeConcatenation() {
        Model m = new Model();
        m.addText("");
        assertEquals("Empty string should result in empty bodyText", "", m.getBodyText());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("x");
        }
        String large = sb.toString();
        m.addText(large);
        assertEquals("BodyText should contain the large string", large, m.getBodyText());
    }
}
