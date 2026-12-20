package ch.qos.logback.core.model;

// ---------------------------------------------------------------------------
//  Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Model}.
 *
 * <p>The suite is built in three logical stages that mimic the “expert” workflow
 * described in the task:</p>
 *
 * <ol>
 *   <li>Extraction of public API (method signatures).</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case / exceptional‑scenario tests that exercise corner‑case
 *       behaviour (null handling, recursion, mutability, etc.).</li>
 * </ol>
 *
 * <p>All tests use only the API that is present in the supplied source file –
 * no external mocking frameworks or subclassing of library types are employed.</p>
 */
public class ModelTest {

    // -----------------------------------------------------------------------
    //  1.  Public API extraction (for documentation / sanity‑check)
    // -----------------------------------------------------------------------
    //   public static Model duplicate(Model)
    //   public void markAsSkipped()
    //   public void deepMarkAsSkipped()
    //   public boolean isSkipped()
    //   public boolean isUnhandled()
    //   public boolean isHandled()
    //   public void markAsHandled()
    //   public String getTag()
    //   public void setTag(String)
    //   public int getLineNumber()
    //   public void setLineNumber(int)
    //   public List<Model> getSubModels()
    //   public void addSubModel(Model)
    //   public String getBodyText()
    //   public void addText(String)
    //   public String idString()
    //   public int hashCode()
    //   public boolean equals(Object)
    //   public String toString()
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    //  2.  Basic functional tests (one per public method)
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("parent");
        original.setLineNumber(10);
        original.addText("hello");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("world");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // Verify top‑level fields are copied
        assertEquals("parent", copy.getTag());
        assertEquals(10, copy.getLineNumber());
        assertEquals("hello", copy.getBodyText());

        // Verify sub‑model is deep‑copied (different instance but equal content)
        assertNotSame(original.getSubModels(), copy.getSubModels());
        assertEquals(1, copy.getSubModels().size());

        Model copyChild = copy.getSubModels().get(0);
        assertNotSame(child, copyChild);
        assertEquals("child", copyChild.getTag());
        assertEquals(20, copyChild.getLineNumber());
        assertEquals("world", copyChild.getBodyText());

        // Mutating the copy must not affect the original
        copyChild.setTag("modified");
        assertEquals("child", child.getTag());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        Model m = new Model();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        root.addSubModel(child1);
        child1.addSubModel(child2);

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        Model m = new Model();
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    @Test
    public void testTagGetterSetter() {
        Model m = new Model();
        m.setTag("myTag");
        assertEquals("myTag", m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        Model m = new Model();
        m.setLineNumber(123);
        assertEquals(123, m.getLineNumber());
    }

    @Test
    public void testSubModelManagement() {
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddTextConcatenation() {
        Model m = new Model();
        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText(" second");
        assertEquals("first second", m.getBodyText());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("elem");
        m.setLineNumber(42);
        assertEquals("<elem> at line 42", m.idString());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        Model a = new Model();
        a.setTag("t");
        a.setLineNumber(1);
        a.addText("txt");

        Model b = new Model();
        b.setTag("t");
        b.setLineNumber(1);
        b.addText("txt");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property – objects should no longer be equal
        b.setLineNumber(2);
        assertNotEquals(a, b);
    }

    @Test
    public void testToStringContainsKeyInfo() {
        Model m = new Model();
        m.setTag("X");
        m.addText("Y");
        String s = m.toString();

        assertThat(s, allOf(
                containsString("Model"),
                containsString("tag=X"),
                containsString("bodyText=Y"),
                containsString("id=") // hashCode part
        ));
    }

    @Test
    public void testResetForReuseRecursively() {
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);

        root.markAsHandled();
        root.markAsSkipped();
        child.markAsHandled();
        child.markAsSkipped();

        // invoke the package‑private method via reflection (since it is not public)
        try {
            java.lang.reflect.Method reset = Model.class.getDeclaredMethod("resetForReuse");
            reset.setAccessible(true);
            reset.invoke(root);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    // -----------------------------------------------------------------------
    //  3.  Edge‑case / exceptional scenario tests
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicateWithEmptySubModelList() {
        Model empty = new Model(); // no sub‑models
        Model copy = Model.duplicate(empty);
        assertNotNull(copy);
        assertTrue(copy.getSubModels().isEmpty());
    }

    @Test
    public void testAddTextWithNullArgument() {
        Model m = new Model();
        // First call with null – should set bodyText to null (no NPE)
        m.addText(null);
        assertNull(m.getBodyText());

        // Subsequent call with non‑null should treat null as a string "null"
        m.addText("text");
        assertEquals("nulltext", m.getBodyText());
    }

    @Test
    public void testIdStringWhenTagIsNull() {
        Model m = new Model();
        m.setLineNumber(99);
        // Expected format: "<null> at line 99"
        assertEquals("<null> at line 99", m.idString());
    }

    @Test
    public void testEqualsWithDifferentSubModelOrder() {
        Model parentA = new Model();
        Model child1 = new Model(); child1.setTag("c1");
        Model child2 = new Model(); child2.setTag("c2");
        parentA.addSubModel(child1);
        parentA.addSubModel(child2);

        Model parentB = new Model();
        // reverse order
        parentB.addSubModel(child2);
        parentB.addSubModel(child1);

        // Since subModels list order matters for List.equals, the two parents are NOT equal
        assertNotEquals(parentA, parentB);
    }

    @Test
    public void testHashCodeStabilityAfterMutation() {
        Model m = new Model();
        m.setTag("a");
        m.setLineNumber(5);
        int hash1 = m.hashCode();

        // mutate a field that participates in hashCode
        m.setTag("b");
        int hash2 = m.hashCode();

        assertNotEquals(hash1, hash2);
    }

    @Test
    public void testEqualsAgainstNullAndDifferentClass() {
        Model m = new Model();
        assertFalse(m.equals(null));
        assertFalse(m.equals("some string"));
    }

    @Test
    public void testDeepMarkAsSkippedOnModelWithoutChildren() {
        Model leaf = new Model();
        leaf.deepMarkAsSkipped(); // should not throw
        assertTrue(leaf.isSkipped());
    }

    @Test
    public void testMakeNewInstanceProducesDistinctObject() {
        // makeNewInstance is protected – we call it via a subclass defined locally.
        class TestModel extends Model {
            @Override
            public Model makeNewInstance() {
                return super.makeNewInstance();
            }
        }
        TestModel tm = new TestModel();
        Model newInst = tm.makeNewInstance();
        assertNotSame(tm, newInst);
        assertTrue(newInst instanceof Model);
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        Model source = new Model();
        source.setTag("srcTag");
        source.setLineNumber(77);
        source.addText("srcBody");

        Model target = new Model();
        target.setTag("oldTag");
        target.setLineNumber(0);
        target.addText("oldBody");

        // mirror is protected – invoke via subclass
        class MirrorTest extends Model {
            public void exposeMirror(Model that) {
                super.mirror(that);
            }
        }
        MirrorTest mt = new MirrorTest();
        mt.exposeMirror(source);

        assertEquals("srcTag", mt.getTag());
        assertEquals(77, mt.getLineNumber());
        assertEquals("srcBody", mt.getBodyText());
    }

}
