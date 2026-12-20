package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertyModel_equals_12_SBTest {

    @Test
    public void testEquals() {
        // create two identical PropertyModel instances
        PropertyModel p1 = new PropertyModel();
        p1.setFile("config.xml");
        p1.setResource("classpath:app.properties");
        p1.setScopeStr("context");
        p1.setValue("someValue");

        PropertyModel p2 = new PropertyModel();
        p2.setFile("config.xml");
        p2.setResource("classpath:app.properties");
        p2.setScopeStr("context");
        p2.setValue("someValue");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric and transitive – both objects should be equal
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // equality with null must be false
        assertFalse(p1.equals(null));

        // equality with a different type must be false
        assertFalse(p1.equals("some string"));

        // change each field one by one and verify inequality
        PropertyModel altered = new PropertyModel();
        altered.setFile("different.xml");
        altered.setResource(p1.getResource());
        altered.setScopeStr(p1.getScopeStr());
        altered.setValue(p1.getValue());
        assertFalse(p1.equals(altered));

        altered.setFile(p1.getFile());
        altered.setResource("differentResource");
        assertFalse(p1.equals(altered));

        altered.setResource(p1.getResource());
        altered.setScopeStr("differentScope");
        assertFalse(p1.equals(altered));

        altered.setScopeStr(p1.getScopeStr());
        altered.setValue("differentValue");
        assertFalse(p1.equals(altered));

        // finally, a fully matching copy should be equal again
        PropertyModel p3 = new PropertyModel();
        p3.setFile(p1.getFile());
        p3.setResource(p1.getResource());
        p3.setScopeStr(p1.getScopeStr());
        p3.setValue(p1.getValue());
        assertThat(p3, Matchers.equalTo(p1));
    }
}
