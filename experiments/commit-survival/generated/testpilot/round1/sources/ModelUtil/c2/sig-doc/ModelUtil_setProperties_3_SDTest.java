package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import java.util.Properties;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelUtil_setProperties_3_SDTest {

    @Test
    public void testSetProperties() {
        // Prepare a mock InterpretationContext
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);

        // Prepare a Properties instance with two entries
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        // -------------------------------------------------
        // 1) Scope.LOCAL  -> should add substitution properties
        // -------------------------------------------------
        ModelUtil.setProperties(ic, props, ActionUtil.Scope.LOCAL);

        // Verify that addSubstitutionProperty was called for each entry
        Mockito.verify(ic).addSubstitutionProperty("key1", "value1");
        Mockito.verify(ic).addSubstitutionProperty("key2", "value2");

        // Verify that no regular properties were added
        Mockito.verify(ic, Mockito.never())
               .addProperty(Mockito.anyString(), Mockito.anyString());

        // Reset the mock to test the next scope independently
        Mockito.reset(ic);

        // -------------------------------------------------
        // 2) Scope.CONTEXT  -> should add regular properties
        // -------------------------------------------------
        ModelUtil.setProperties(ic, props, ActionUtil.Scope.CONTEXT);

        // Verify that addProperty was called for each entry
        Mockito.verify(ic).addProperty("key1", "value1");
        Mockito.verify(ic).addProperty("key2", "value2");

        // Verify that no substitution properties were added
        Mockito.verify(ic, Mockito.never())
               .addSubstitutionProperty(Mockito.anyString(), Mockito.anyString());
    }
}
