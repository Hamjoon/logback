package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createCompositeConverter_3_STest {

    @Test
    public void testCreateCompositeConverter() {
        // Arrange: create a Compiler instance and a CompositeNode whose converter class
        // is NOT a CompositeConverter (LiteralConverter is a simple Converter).
        Compiler compiler = new Compiler();

        CompositeNode cn = new CompositeNode();
        cn.setName("literal");                     // name used only for error messages
        cn.setConverterClass(LiteralConverter.class); // not a CompositeConverter

        // Act: invoke the method under test
        CompositeConverter<?> result = compiler.createCompositeConverter(cn);

        // Assert: the result must be null because the converter class is not a CompositeConverter
        assertNull("Expected null when converter class is not a CompositeConverter", result);

        // Also verify that an ErrorStatus was added to the compiler's status manager
        StatusManager sm = compiler.getStatusManager();
        assertNotNull("StatusManager should not be null", sm);
        boolean hasErrorStatus = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("literal"));
        assertTrue("Expected an ErrorStatus mentioning the node name", hasErrorStatus);
    }
}
