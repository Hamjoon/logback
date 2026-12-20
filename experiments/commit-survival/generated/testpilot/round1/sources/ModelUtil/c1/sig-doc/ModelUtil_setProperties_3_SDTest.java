package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtil_setProperties_3_SDTest {

    @Test
    public void testSetProperties() {
        // ------------------------------------------------------------
        // 1. Prepare a real ModelInterpretationContext backed by a
        //    ContextBase (the default implementation used by Logback).
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        // make sure the context is properly started – some Logback classes
        // expect a started context.
        context.start();

        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // ------------------------------------------------------------
        // 2. Create a Properties instance with a couple of entries.
        // ------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("testKey1", "testValue1");
        props.setProperty("testKey2", "testValue2");

        // ------------------------------------------------------------
        // 3. Invoke the method under test using the LOCAL scope.
        // ------------------------------------------------------------
        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        // ------------------------------------------------------------
        // 4. Verify that the properties have been added to the underlying
        //    InterpretationContext.  ModelInterpretationContext delegates
        //    property handling to its internal InterpretationContext, which
        //    can be queried via getInterpretationContext().
        // ------------------------------------------------------------
        assertEquals("testValue1", mic.getInterpretationContext().getProperty("testKey1"));
        assertEquals("testValue2", mic.getInterpretationContext().getProperty("testKey2"));

        // ------------------------------------------------------------
        // 5. Verify that a property not present in the supplied Properties
        //    is still absent (i.e. the method does not introduce spurious
        //    entries).
        // ------------------------------------------------------------
        assertNull(mic.getInterpretationContext().getProperty("nonExistingKey"));

        // ------------------------------------------------------------
        // 6. Re‑invoke with a new set of properties that overwrite an
        //    existing key and add a fresh one, using the CONTEXT scope.
        //    The expected behaviour is that the existing key is replaced
        //    and the new key appears.
        // ------------------------------------------------------------
        Properties secondProps = new Properties();
        secondProps.setProperty("testKey1", "newValue1");   // overwrite
        secondProps.setProperty("testKey3", "testValue3"); // new entry

        ModelUtil.setProperties(mic, secondProps, Scope.CONTEXT);

        assertEquals("newValue1", mic.getInterpretationContext().getProperty("testKey1"));
        assertEquals("testValue2", mic.getInterpretationContext().getProperty("testKey2"));
        assertEquals("testValue3", mic.getInterpretationContext().getProperty("testKey3"));
    }
}
