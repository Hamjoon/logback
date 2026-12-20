package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Proxy;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_STest {

    /**
     * Minimal concrete {@link Model} implementation that satisfies all abstract
     * members of the Logback {@code Model} class. All methods are no‑ops or
     * return harmless defaults – they are only needed so that the test can
     * instantiate {@code Model} objects.
     */
    private static class TestModel extends Model {
        @Override public void addChild(Model child) { /* no‑op */ }

        @Override public void setParent(Model parent) { /* no‑op */ }

        @Override public Model getParent() { return null; }

        @Override public boolean getInError() { return false; }

        @Override public void setInError(boolean inError) { /* no‑op */ }

        @Override public String getModelName() { return null; }

        @Override public void setModelName(String modelName) { /* no‑op */ }

        @Override public String getElementPath() { return null; }

        @Override public void setElementPath(String elementPath) { /* no‑op */ }

        @Override public String getElementId() { return null; }

        @Override public void setElementId(String elementId) { /* no‑op */ }

        @Override public String getElementTag() { return null; }

        @Override public void setElementTag(String elementTag) { /* no‑op */ }

        @Override public String getElementName() { return null; }

        @Override public void setElementName(String elementName) { /* no‑op */ }

        @Override public String getElementNamespaceURI() { return null; }

        @Override public void setElementNamespaceURI(String elementNamespaceURI) { /* no‑op */ }

        @Override public String getElementNamespacePrefix() { return null; }

        @Override public void setElementNamespacePrefix(String elementNamespacePrefix) { /* no‑op */ }

        @Override public Attributes getElementAttributes() { return null; }

        @Override public void setElementAttributes(Attributes attributes) { /* no‑op */ }

        @Override public String getElementBody() { return null; }

        @Override public void setElementBody(String elementBody) { /* no‑op */ }

        @Override public int getElementLineNumber() { return 0; }

        @Override public void setElementLineNumber(int lineNumber) { /* no‑op */ }

        @Override public int getElementColumnNumber() { return 0; }

        @Override public void setElementColumnNumber(int columnNumber) { /* no‑op */ }

        @Override public Location getElementLocation() { return null; }

        @Override public void setElementLocation(Location location) { /* no‑op */ }
    }

    /**
     * Creates a dummy {@link SaxEventInterpreter} using a dynamic proxy.
     * All invoked methods simply return {@code null} (or the default value
     * for primitive return types). This is sufficient because the
     * {@code popModel()} logic under test does not interact with the
     * interpreter.
     */
    private static SaxEventInterpreter dummyInterpreter() {
        return (SaxEventInterpreter) Proxy.newProxyInstance(
                SaxEventInterpreter.class.getClassLoader(),
                new Class[]{SaxEventInterpreter.class},
                (proxy, method, args) -> {
                    // Return default values for primitive return types
                    Class<?> returnType = method.getReturnType();
                    if (returnType.isPrimitive()) {
                        if (returnType == boolean.class) return false;
                        if (returnType == byte.class)    return (byte) 0;
                        if (returnType == short.class)   return (short) 0;
                        if (returnType == int.class)     return 0;
                        if (returnType == long.class)    return 0L;
                        if (returnType == float.class)   return 0f;
                        if (returnType == double.class)  return 0d;
                        if (returnType == char.class)    return '\0';
                    }
                    return null;
                });
    }

    @Test
    public void testPopModel() {
        // Arrange: create a context and the SaxEventInterpretationContext under test
        Context context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, dummyInterpreter());

        // Create two simple Model instances
        Model modelA = new TestModel();
        Model modelB = new TestModel();

        // Push the models onto the internal model stack
        ic.pushModel(modelA);
        ic.pushModel(modelB);

        // Act & Assert: first pop should return the last pushed model (modelB)
        Model poppedFirst = ic.popModel();
        assertSame("popModel should return the most recently pushed model", modelB, poppedFirst);

        // Second pop should return the remaining model (modelA)
        Model poppedSecond = ic.popModel();
        assertSame("popModel should return the next model after the first pop", modelA, poppedSecond);

        // The stack is now empty; further pop should return null (no exception)
        Model poppedThird = ic.popModel();
        assertNull("popModel on an empty stack should return null", poppedThird);
    }
}
