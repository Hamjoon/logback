package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_STest {

    @Test
    public void testCreateCompositeConverter() {
        // -------------------------------------------------
        // Arrange: build a CompositeNode whose converter class
        // is NOT a CompositeConverter (LiteralConverter is a simple Converter)
        // -------------------------------------------------
        CompositeNode cn = new CompositeNode("literal");
        // The setConverterClass method expects a Class<? extends CompositeConverter>,
        // so we have to use a raw cast to bypass the compile‑time check.
        cn.setConverterClass((Class) LiteralConverter.class);

        // Compiler needs a root node and a rule‑registry map.
        Compiler compiler = new Compiler(cn, Collections.emptyMap());

        // -------------------------------------------------
        // Act: invoke the method under test
        // -------------------------------------------------
        CompositeConverter<?> result = compiler.createCompositeConverter(cn);

        // -------------------------------------------------
        // Assert: result must be null and an ErrorStatus must be recorded
        // -------------------------------------------------
        assertNull("Expected null when converter class is not a CompositeConverter", result);

        StatusManager sm = compiler.getStatusManager();
        assertNotNull("StatusManager should not be null", sm);
        boolean hasErrorStatus = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("literal"));
        assertTrue("Expected an ErrorStatus mentioning the node name", hasErrorStatus);
    }
}
