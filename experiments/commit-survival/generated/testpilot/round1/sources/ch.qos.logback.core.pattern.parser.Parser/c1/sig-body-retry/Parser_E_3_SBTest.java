package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_E_3_SBTest {

    @Test
    public void testE() throws Exception {
        // Pattern containing two conversion specifiers – this forces E() to create
        // a linked list of two nodes (first node with a next node).
        Parser parser = new Parser("%msg %level");

        // Invoke the package‑private method E() via reflection (the test class is in the same package).
        Method eMethod = Parser.class.getDeclaredMethod("E");
        eMethod.setAccessible(true);
        Object firstNode = eMethod.invoke(parser);

        // Basic sanity checks on the returned node chain.
        assertNotNull("E() should return a non‑null first node", firstNode);

        // The Node class has a field named 'converter' – verify it is present.
        Field converterField = firstNode.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object firstConverter = converterField.get(firstNode);
        assertNotNull("First node should contain a converter", firstConverter);

        // The Node class also has a field named 'next' – retrieve the second node.
        Field nextField = firstNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object secondNode = nextField.get(firstNode);
        assertNotNull("When two conversion words are present, first node must have a next node", secondNode);

        // Verify the second node also has a converter.
        Object secondConverter = converterField.get(secondNode);
        assertNotNull("Second node should also contain a converter", secondConverter);

        // No further nodes should exist for this simple pattern.
        Object thirdNode = nextField.get(secondNode);
        assertNull("There should be no third node for the given pattern", thirdNode);
    }
}
