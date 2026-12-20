package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportModel}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code className} (including null and empty values).</li>
 *   <li>Protected {@code makeNewInstance()} – exercised via reflection.</li>
 *   <li>Protected {@code mirror(Model)} – exercised via reflection and verifies that both
 *       the {@code ImportModel} specific field and the fields inherited from {@link Model}
 *       are copied.</li>
 *   <li>Interaction with {@link Model#duplicate(Model)} which internally uses
 *       {@code makeNewInstance()} and {@code mirror(Model)}.</li>
 * </ul>
 * No external mocking frameworks are used – all objects are real instances created
 * through the public constructors / factory methods defined in the source code.
 * </p>
 */
public class ImportModelTest {

    /**
     * Utility to invoke a protected method on an object via reflection.
     *
     * @param target the object on which the method is invoked
     * @param methodName the name of the method
     * @param paramTypes the parameter types (use {@code new Class[0]} for no‑arg)
     * @param args the arguments to pass
     * @return the result of the method invocation (or {@code null} for void)
     * @throws Exception if reflection fails
     */
    private static Object invokeProtected(Object target, String methodName,
                                          Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* -------------------------------------------------------------
     *  Test getClassName() / setClassName()
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetClassName_normalValue() {
        ImportModel im = new ImportModel();
        String expected = "com.example.MyClass";
        im.setClassName(expected);
        assertEquals("Getter should return the value set by the setter", expected, im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_nullValue() {
        ImportModel im = new ImportModel();
        im.setClassName(null);
        assertNull("Getter should return null when setter was given null", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_emptyString() {
        ImportModel im = new ImportModel();
        im.setClassName("");
        assertEquals("Getter should correctly return empty string", "", im.getClassName());
    }

    /* -------------------------------------------------------------
     *  Test protected makeNewInstance()
     * ------------------------------------------------------------- */

    @Test
    public void testMakeNewInstance_returnsDistinctImportModel() throws Exception {
        ImportModel original = new ImportModel();
        original.setClassName("original");
        original.setTag("tag");
        original.setLineNumber(42);

        // invoke protected makeNewInstance()
        ImportModel copy = (ImportModel) invokeProtected(original, "makeNewInstance",
                new Class<?>[0]);

        assertNotSame("makeNewInstance should return a new instance, not the original",
                original, copy);
        assertTrue("Returned instance must be of type ImportModel", copy instanceof ImportModel);
        // The new instance should be empty – fields not yet mirrored
        assertNull("className should be null in freshly created instance", copy.getClassName());
        assertNull("tag should be null in freshly created instance", copy.getTag());
        assertEquals("lineNumber should be 0 in freshly created instance", 0, copy.getLineNumber());
    }

    /* -------------------------------------------------------------
     *  Test protected mirror(Model)
     * ------------------------------------------------------------- */

    @Test
    public void testMirror_copiesAllFields() throws Exception {
        // source model – fully populated
        ImportModel source = new ImportModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("some body text");
        source.addSubModel(new ImportModel()); // add a child to check collection copy

        // destination model – initially empty
        ImportModel dest = new ImportModel();

        // invoke protected mirror()
        invokeProtected(dest, "mirror", new Class<?>[]{Model.class}, source);

        // Verify ImportModel‑specific field
        assertEquals("className must be copied by mirror()", source.getClassName(), dest.getClassName());

        // Verify fields defined in Model
        assertEquals("tag must be copied by mirror()", source.getTag(), dest.getTag());
        assertEquals("lineNumber must be copied by mirror()", source.getLineNumber(), dest.getLineNumber());
        assertEquals("body text must be copied by mirror()", source.getBodyText(), dest.getBodyText());

        // Sub‑models list should be copied (shallow copy – same elements)
        assertEquals("sub‑model list size must match after mirror()", source.getSubModels().size(),
                dest.getSubModels().size());
        assertThat("sub‑model list must contain the same element reference",
                dest.getSubModels(), contains(source.getSubModels().get(0)));
    }

    @Test
    public void testMirror_withNullClassName() throws Exception {
        ImportModel source = new ImportModel();
        source.setClassName(null);
        source.setTag("tag");
        ImportModel dest = new ImportModel();
        dest.setClassName("willBeOverwritten");

        invokeProtected(dest, "mirror", new Class<?>[]{Model.class}, source);

        assertNull("className should become null after mirroring a source with null", dest.getClassName());
        assertEquals("Other fields still copied", "tag", dest.getTag());
    }

    /* -------------------------------------------------------------
     *  Test Model.duplicate(Model) – which uses makeNewInstance & mirror
     * ------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesDeepCopy() {
        ImportModel original = new ImportModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(123);
        original.addText("dup body");
        ImportModel child = new ImportModel();
        child.setClassName("child.Class");
        original.addSubModel(child);

        Model duplicate = Model.duplicate(original); // static factory

        assertNotSame("duplicate must be a new instance", original, duplicate);
        assertTrue("duplicate should be an ImportModel", duplicate instanceof ImportModel);
        ImportModel dupImport = (ImportModel) duplicate;

        // Verify all fields are equal
        assertEquals(original.getClassName(), dupImport.getClassName());
        assertEquals(original.getTag(), dupImport.getTag());
        assertEquals(original.getLineNumber(), dupImport.getLineNumber());
        assertEquals(original.getBodyText(), dupImport.getBodyText());

        // Sub‑model list shallow‑copied (same child reference)
        assertEquals(1, dupImport.getSubModels().size());
        assertSame(child, dupImport.getSubModels().get(0));
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks for equals / hashCode inherited from Model
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_consistency() {
        ImportModel a = new ImportModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);

        ImportModel b = new ImportModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);

        assertTrue("Two objects with same state should be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        b.setClassName("B");
        assertFalse("Changing a field must break equality", a.equals(b));
    }
}
