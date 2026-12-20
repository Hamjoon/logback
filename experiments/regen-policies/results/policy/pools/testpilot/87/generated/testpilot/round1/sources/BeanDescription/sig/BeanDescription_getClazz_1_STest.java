package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        // Test with a standard JDK class
        BeanDescription bdString = new BeanDescription(String.class);
        assertEquals("The clazz returned should be String.class", String.class, bdString.getClazz());

        // Test with a custom local class
        class LocalDummy {}
        BeanDescription bdLocal = new BeanDescription(LocalDummy.class);
        assertEquals("The clazz returned should be the LocalDummy class", LocalDummy.class, bdLocal.getClazz());
    }
}
