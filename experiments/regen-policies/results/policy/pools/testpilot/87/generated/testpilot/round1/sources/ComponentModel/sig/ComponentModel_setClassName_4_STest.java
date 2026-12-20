package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ComponentModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        ComponentModel model = new ComponentModel();

        // Normal non‑null value
        String className = "ch.qos.logback.core.AppenderBase";
        model.setClassName(className);
        assertThat(model.getClassName(), Matchers.is(className));

        // Setting to null should result in a null property
        model.setClassName(null);
        assertNull(model.getClassName());
    }
}
