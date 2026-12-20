package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtil_setProperties_3_STest {

    @Test
    public void testSetProperties() {
        // -------------------------------------------------
        // Prepare a Properties instance with two entries
        // -------------------------------------------------
        Properties props = new Properties();
        props.setProperty("key1", "val1");
        props.setProperty("key2", "val2");

        // -------------------------------------------------
        // 1) LOCAL scope – ModelInterpretationContext should receive
        //    the properties via addSubstitutionProperty(...)
        // -------------------------------------------------
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(mockIc, props, Scope.LOCAL);

        // verify that each property was added exactly once
        Mockito.verify(mockIc, Mockito.times(1)).addSubstitutionProperty("key1", "val1");
        Mockito.verify(mockIc, Mockito.times(1)).addSubstitutionProperty("key2", "val2");

        // -------------------------------------------------
        // 2) SYSTEM scope – the properties must be set as
        //    system properties. We also make sure we restore the
        //    original state after the test.
        // -------------------------------------------------
        String originalKey1 = System.getProperty("key1");
        String originalKey2 = System.getProperty("key2");

        try {
            // the ModelInterpretationContext argument is irrelevant for SYSTEM scope,
            // so we can pass a dummy mock.
            ModelUtil.setProperties(Mockito.mock(ModelInterpretationContext.class), props, Scope.SYSTEM);

            // assert that the system properties have been updated
            assertEquals("val1", System.getProperty("key1"));
            assertEquals("val2", System.getProperty("key2"));
        } finally {
            // restore original system properties (or clear them if they were absent)
            if (originalKey1 != null) {
                System.setProperty("key1", originalKey1);
            } else {
                System.clearProperty("key1");
            }
            if (originalKey2 != null) {
                System.setProperty("key2", originalKey2);
            } else {
                System.clearProperty("key2");
            }
        }
    }
}
