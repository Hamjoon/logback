package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SerializeModelModelTest {

    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();

        // default should be null
        assertNull(model.getFile());

        // set a non‑null value
        String path = "/tmp/logback.xml";
        model.setFile(path);
        assertEquals(path, model.getFile());

        // set null again
        model.setFile(null);
        assertNull(model.getFile());
    }

    @Test
    public void testEqualsReflexiveAndNullAndOtherClass() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("file.txt");
        model.setTag("myTag");
        model.setLineNumber(42);

        // reflexive
        assertTrue(model.equals(model));

        // compare with null
        assertFalse(model.equals(null));

        // compare with an object of a different class
        assertFalse(model.equals("some string"));
    }

    @Test
    public void testEqualsSymmetricAndConsistent() throws Exception {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        // make them equal in the super class part
        a.setTag("tag");
        b.setTag("tag");
        a.setLineNumber(7);
        b.setLineNumber(7);

        // files are equal (both null)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // set same file value
        a.setFile("config.xml");
        b.setFile("config.xml");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // change file only on one side – should break equality
        a.setFile("different.xml");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // revert file and change a super‑class field – should also break equality
        a.setFile("config.xml");
        a.setTag("differentTag");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SerializeModelModel first = new SerializeModelModel();
        SerializeModelModel second = new SerializeModelModel();

        // make them equal
        first.setTag("tag");
        second.setTag("tag");
        first.setLineNumber(1);
        second.setLineNumber(1);
        first.setFile("file.txt");
        second.setFile("file.txt");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        // change a field – hashCodes should diverge (not required but highly likely)
        second.setFile("other.txt");
        assertNotEquals(first, second);
        // we don't assert hashCode inequality because hash collisions are possible,
        // but we can still check that at least one of them changed
        assertNotEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("orig.xml");
        original.setTag("origTag");
        original.setLineNumber(99);

        // Use reflection to access the protected method
        Method makeNewInstanceMethod = SerializeModelModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstanceObj = makeNewInstanceMethod.invoke(original);

        assertNotNull(newInstanceObj);
        assertTrue(newInstanceObj instanceof SerializeModelModel);
        SerializeModelModel newInstance = (SerializeModelModel) newInstanceObj;

        // The new instance must be a different object
        assertNotSame(original, newInstance);

        // All fields should be in their default state (null / 0)
        assertNull(newInstance.getFile());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
    }
}
