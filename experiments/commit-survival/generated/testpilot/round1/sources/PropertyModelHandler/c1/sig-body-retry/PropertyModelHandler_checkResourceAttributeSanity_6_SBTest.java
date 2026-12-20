package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_checkResourceAttributeSanity_6_SBTest {

    @Test
    public void testCheckResourceAttributeSanity() {
        // PropertyModelHandler requires a Context in its constructor.
        PropertyModelHandler handler = new PropertyModelHandler(new ContextBase());

        // Case 1: resource set, others null/empty -> should be true
        PropertyModel pm1 = new PropertyModel();
        pm1.setResource("classpath:myfile.xml");
        pm1.setName(null);
        pm1.setValue(null);
        pm1.setFile(null);
        assertTrue("Expected true when only resource is set", handler.checkResourceAttributeSanity(pm1));

        // Case 2: resource empty -> should be false
        PropertyModel pm2 = new PropertyModel();
        pm2.setResource("");
        pm2.setName(null);
        pm2.setValue(null);
        pm2.setFile(null);
        assertFalse("Expected false when resource is empty", handler.checkResourceAttributeSanity(pm2));

        // Case 3: resource null -> should be false
        PropertyModel pm3 = new PropertyModel();
        pm3.setResource(null);
        pm3.setName(null);
        pm3.setValue(null);
        pm3.setFile(null);
        assertFalse("Expected false when resource is null", handler.checkResourceAttributeSanity(pm3));

        // Case 4: resource set but name also set -> should be false
        PropertyModel pm4 = new PropertyModel();
        pm4.setResource("classpath:myfile.xml");
        pm4.setName("someName");
        pm4.setValue(null);
        pm4.setFile(null);
        assertFalse("Expected false when name is also set", handler.checkResourceAttributeSanity(pm4));

        // Case 5: resource set but value also set -> should be false
        PropertyModel pm5 = new PropertyModel();
        pm5.setResource("classpath:myfile.xml");
        pm5.setName(null);
        pm5.setValue("someValue");
        pm5.setFile(null);
        assertFalse("Expected false when value is also set", handler.checkResourceAttributeSanity(pm5));

        // Case 6: resource set but file also set -> should be false
        PropertyModel pm6 = new PropertyModel();
        pm6.setResource("classpath:myfile.xml");
        pm6.setName(null);
        pm6.setValue(null);
        pm6.setFile("myfile.xml");
        assertFalse("Expected false when file is also set", handler.checkResourceAttributeSanity(pm6));
    }
}
