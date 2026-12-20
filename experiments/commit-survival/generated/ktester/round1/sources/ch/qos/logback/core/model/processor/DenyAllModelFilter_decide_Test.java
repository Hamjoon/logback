package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DenyAllModelFilter_decide_Test {

    private DenyAllModelFilter filter;

    @Mock
    private Model // a mock is sufficient – the implementation does not inspect it
    model;

    @Mock
    private Model // not required for the logic, but kept for completeness
    mockModel;

    /**
     * A minimal concrete implementation of {@link Model}.
     *
     * <p>The real {@code Model} hierarchy in Logback is much richer, but for the purpose
     * of this test we only need an object that satisfies the type system – the filter
     * does not inspect it.</p>
     */
    private static class DummyModel extends Model {
        // No behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new DenyAllModelFilter();
    }

    /**
     * Supplies the arguments for {@link #decideShouldAlwaysReturnDeny(Model)}.
     *
     * @return a stream containing {@code null} and a {@link DummyModel} instance.
     */
    private static Stream<Arguments> modelProvider() {
        return Stream.of(Arguments.of((Model) null), Arguments.of(new DummyModel()));
    }

    @Test
    void decideShouldAlwaysReturnDeny() {
        // GIVEN: a mock Model instance (already provided by @Mock)
        // WHEN
        FilterReply reply = filter.decide(model);
        // THEN
        assertEquals(FilterReply.DENY, reply, "DenyAllModelFilter.decide(...) must always return FilterReply.DENY");
    }
}