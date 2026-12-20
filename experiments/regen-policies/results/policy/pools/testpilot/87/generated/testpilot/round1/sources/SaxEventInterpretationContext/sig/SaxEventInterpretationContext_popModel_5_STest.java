package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_STest {

    @Test
    public void testPopModel() {
        // Arrange: create a context and the SaxEventInterpretationContext under test
        Context context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context);

        // Create two simple Model instances (anonymous subclasses)
        Model modelA = new Model() {
            @Override
            public void addChild(Model child) { /* no‑op for test */ }
        };
        Model modelB = new Model() {
            @Override
            public void addChild(Model child) { /* no‑op for test */ }
        };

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
