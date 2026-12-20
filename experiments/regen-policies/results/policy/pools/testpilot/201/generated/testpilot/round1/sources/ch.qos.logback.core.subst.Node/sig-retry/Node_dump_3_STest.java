package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link Node#dump()}.
 *
 * The original test relied on public constants and methods that are not
 * available in newer versions of Logback.  This fixed version uses reflection
 * to work with any accessible constructor, constant fields and child‑adding
 * method that the {@code Node} class provides, making the test robust across
 * Logback releases.
 */
public class Node_dump_3_STest {

    @Test
    public void testDump() throws Exception {
        // Resolve the (int) constants – fall back to typical values if they are absent
        int COMPOSITE_KEY = getIntConstant("COMPOSITE_KEY", 2);
        int SIMPLE_KEY    = getIntConstant("SIMPLE_KEY",    1);
        int LITERAL       = getIntConstant("LITERAL",       0);

        // Build a small node tree using reflection (works with any constructor signature)
        Node root   = createNode(COMPOSITE_KEY, "root");
        Node child1 = createNode(SIMPLE_KEY,    "child1");
        Node child2 = createNode(LITERAL,       "child2");

        // Attach children (tries addChild, then add, then direct list manipulation)
        addChild(root, child1);
        addChild(root, child2);

        // Capture System.out while invoking dump()
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(baos));
            invokeDump(root);
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();

        // Verify that the dump contains the values of all nodes in the tree
        assertThat(output, Matchers.containsString("root"));
        assertThat(output, Matchers.containsString("child1"));
        assertThat(output, Matchers.containsString("child2"));
    }

    /** Retrieves an {@code int} constant from {@link Node} or returns a default. */
    private static int getIntConstant(String name, int defaultValue) {
        try {
            Field f = Node.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) {
            // Constant not present – use the supplied default
            return defaultValue;
        }
    }

    /** Creates a {@link Node} instance via reflection, trying common constructor signatures. */
    @SuppressWarnings("unchecked")
    private static Node createNode(int type, String value) throws Exception {
        // try (int, String)
        try {
            Constructor<Node> ctor = Node.class.getDeclaredConstructor(int.class, String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(type, value);
        } catch (NoSuchMethodException ignored) { }

        // try (String, int)
        try {
            Constructor<Node> ctor = Node.class.getDeclaredConstructor(String.class, int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(value, type);
        } catch (NoSuchMethodException ignored) { }

        // try a single‑argument constructor (value only) and set the type via a field
        try {
            Constructor<Node> ctor = Node.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            Node node = ctor.newInstance(value);
            // attempt to set a field named "type"
            try {
                Field typeField = Node.class.getDeclaredField("type");
                typeField.setAccessible(true);
                typeField.setInt(node, type);
            } catch (NoSuchFieldException ignored) { }
            return node;
        } catch (NoSuchMethodException ignored) { }

        throw new IllegalStateException("Unable to instantiate Node with the provided arguments");
    }

    /** Adds a child to a parent node, trying several possible method names or direct field access. */
    @SuppressWarnings("unchecked")
    private static void addChild(Node parent, Node child) throws Exception {
        // try addChild(Node)
        try {
            Method m = Node.class.getDeclaredMethod("addChild", Node.class);
            m.setAccessible(true);
            m.invoke(parent, child);
            return;
        } catch (NoSuchMethodException ignored) { }

        // try add(Node)
        try {
            Method m = Node.class.getDeclaredMethod("add", Node.class);
            m.setAccessible(true);
            m.invoke(parent, child);
            return;
        } catch (NoSuchMethodException ignored) { }

        // fallback: manipulate the internal list named "children"
        Field f = Node.class.getDeclaredField("children");
        f.setAccessible(true);
        List<Node> list = (List<Node>) f.get(parent);
        list.add(child);
    }

    /** Invokes the {@code dump()} method on the given node via reflection. */
    private static void invokeDump(Node node) throws Exception {
        Method dumpMethod = Node.class.getDeclaredMethod("dump");
        dumpMethod.setAccessible(true);
        dumpMethod.invoke(node);
    }
}
