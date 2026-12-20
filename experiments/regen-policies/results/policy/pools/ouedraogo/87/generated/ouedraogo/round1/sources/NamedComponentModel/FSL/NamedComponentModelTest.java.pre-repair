package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link NamedComponentModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction via {@code makeNewInstance}</li>
 *   <li>Getter/Setter for {@code name}</li>
 *   <li>Mirroring of fields (including inherited fields)</li>
 *   <li>{@code equals} and {@code hashCode} contract</li>
 *   <li>{@code toString} representation</li>
 * </ul>
 */
public class NamedComponentModelTest {

    /**
     * Verify that {@code makeNewInstance} creates a fresh instance of the same type.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("original");
        original.setClassName("classA");
        original.setTag("tagA");
        original.addText("body");

        NamedComponentModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new object", original, copy);
        assertTrue("New instance must be of type NamedComponentModel", copy instanceof NamedComponentModel);
        // default values – none of the fields should be pre‑populated
        assertNull("Name should be null in a fresh instance", copy.getName());
        assertNull("className should be null in a fresh instance", copy.getClassName());
        assertNull("tag should be null in a fresh instance", copy.getTag());
        assertNull("bodyText should be null in a fresh instance", copy.getBodyText());
    }

    /**
     * Simple getter/setter test for the {@code name} property.
     */
    @Test
    public void testSetAndGetName() {
        NamedComponentModel model = new NamedComponentModel();

        // null name
        model.setName(null);
        assertNull(model.getName());

        // non‑null name
        String expected = "myComponent";
        model.setName(expected);
        assertEquals(expected, model.getName());
    }

    /**
     * Ensure that {@code mirror} copies both the {@code name} field and the
     * fields defined in the super‑class {@link ComponentModel}.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model – fully populated
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        // target model – initially empty
        NamedComponentModel target = new NamedComponentModel();
        target.setName("different");
        target.setClassName("differentClass");
        target.setTag("differentTag");
        target.addText("differentBody");

        // perform mirroring
        target.mirror(source);

        // verify that all fields now match the source
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("bodyText should be mirrored", source.getBodyText(), target.getBodyText());
    }

    /**
     * Test the {@code equals} and {@code hashCode} contract.
     */
    @Test
    public void testEqualsAndHashCode() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("component");
        a.setClassName("cls");
        a.setTag("tg");
        a.addText("txt");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("component");
        b.setClassName("cls");
        b.setTag("tg");
        b.addText("txt");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // change name – should break equality
        b.setName("different");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // restore name, change superclass field (className)
        b.setName("component");
        b.setClassName("differentCls");
        assertFalse(a.equals(b));

        // compare with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /**
     * Verify that {@code toString} contains the values of all relevant fields.
     */
    @Test
    public void testToStringContainsAllFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("myClass");
        model.setTag("myTag");
        model.addText("myBody");

        String s = model.toString();

        // Basic structure check
        assertThat(s, startsWith("NamedComponentModel ["));
        // Each field must appear with its value
        assertThat(s, containsString("name=myName"));
        assertThat(s, containsString("className=myClass"));
        assertThat(s, containsString("tag=myTag"));
        assertThat(s, containsString("bodyText=myBody"));
        // Closing bracket
        assertThat(s, endsWith("]"));
    }

    /**
     * Ensure that two distinct instances with {@code null} names are still
     * comparable based on the superclass fields.
     */
    @Test
    public void testEqualsWithNullNames() {
        NamedComponentModel x = new NamedComponentModel();
        x.setName(null);
        x.setClassName("cls");
        x.setTag("tg");

        NamedComponentModel y = new NamedComponentModel();
        y.setName(null);
        y.setClassName("cls");
        y.setTag("tg");

        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());
    }
}
