package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import static org.junit.Assert.*;

public class MockInitialContextFactory_initialize_1_STest {

    @Test
    public void testInitialize() {
        // Invoke the method under test
        MockInitialContextFactory.initialize();

        // Verify that the system property used by JNDI points to the mock factory
        String factoryClassName = System.getProperty("java.naming.factory.initial");
        assertEquals("System property java.naming.factory.initial should be set to the mock factory class name",
                MockInitialContextFactory.class.getName(),
                factoryClassName);

        // Verify that an InitialContext can be created without throwing an exception
        try {
            InitialContext ctx = new InitialContext();
            assertNotNull("InitialContext should not be null after initialization", ctx);
        } catch (NamingException e) {
            fail("NamingException was thrown while creating InitialContext after MockInitialContextFactory.initialize(): " + e);
        }
    }
}
