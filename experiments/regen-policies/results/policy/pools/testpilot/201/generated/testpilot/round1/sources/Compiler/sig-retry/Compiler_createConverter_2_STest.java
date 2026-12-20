package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;   // corrected import
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createConverter_2_STest {

    @Test
    public void testCreateConverter() {
        // Arrange – a Compiler with a real ContextBase
        ContextBase context = new ContextBase();

        // The Compiler needs a root node and a rule‑registry map.
        Node<Object> root = new Node<>(null);
        Map<String, String> emptyRuleRegistry = new HashMap<>();
        Compiler<Object> compiler = new Compiler<>(root, emptyRuleRegistry);
        compiler.setContext(context);

        // Arrange – a SimpleKeywordNode that refers to a non‑existent converter class
        SimpleKeywordNode<Object> kn = new SimpleKeywordNode<>(null,
                "nonexistentConverter",
                new ArrayList<>());

        // Act – invoke the package‑private createConverter method
        Converter<?> converter = compiler.createConverter(kn);

        // Assert – the returned converter should be a LiteralConverter (fallback behaviour)
        assertThat(converter, instanceOf(LiteralConverter.class));

        // Assert – an ErrorStatus should have been added to the context
        StatusManager sm = context.getStatusManager();
        List<ErrorStatus> errorStatuses = new ArrayList<>();
        for (Object statusObj : sm.getCopyOfStatusList()) {
            if (statusObj instanceof ErrorStatus) {
                errorStatuses.add((ErrorStatus) statusObj);
            }
        }
        assertThat("An ErrorStatus must be recorded", errorStatuses,
                hasSize(greaterThanOrEqualTo(1)));

        // The message should mention the keyword that could not be instantiated
        boolean messageMatches = errorStatuses.stream()
                .anyMatch(es -> es.getMessage().contains("nonexistentConverter"));
        assertTrue("ErrorStatus message should contain the problematic keyword", messageMatches);
    }
}
