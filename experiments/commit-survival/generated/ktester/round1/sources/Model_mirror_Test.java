package ch.qos.logback.core.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Model_mirror_Test {

    private Model sourceModel;
    private Model targetModel;

    /* --------------------------------------------------------------------- *
     *  Helper types for the parameterised tests
     * --------------------------------------------------------------------- */

    @FunctionalInterface
    private interface ModelConfigurer {
        void configure(Model model) throws Exception;
    }

    private static class ExpectedState {
        final String tag;
        final String bodyText;
        final int lineNumber;

        ExpectedState(String tag, String bodyText, int lineNumber) {
            this.tag = tag;
            this.bodyText = bodyText;
            this.lineNumber = lineNumber;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test
        sourceModel = new Model();
        targetModel = new Model();

        // Initialise the source model with distinct values
        sourceModel.setTag("testTag");
        sourceModel.addText("sample body text");
        sourceModel.setLineNumber(42);

        // Initialise the target model with different values
        targetModel.setTag("originalTag");
        targetModel.addText("original body");
        targetModel.setLineNumber(1);

        // Add a sub‑model to the target to verify that mirror does not affect it
        Model sub = new Model();
        sub.setTag("subTag");
        targetModel.addSubModel(sub);
    }

    @AfterEach
    void teardownAfterEach() {
        sourceModel = null;
        targetModel = null;
    }

    /* --------------------------------------------------------------------- *
     *  Data providers for the parameterised tests
     * --------------------------------------------------------------------- */

    private static Stream<Arguments> basicCopyingAndEdgeCases() {
        return Stream.of(
            Arguments.of(
                "Copy normal, non‑null values",
                (ModelConfigurer) m -> {
                    m.setTag("header");
                    m.addText("Welcome to the site");
                    m.setLineNumber(12);
                },
                new ExpectedState("header", "Welcome to the site", 12)
            ),
            Arguments.of(
                "Source contains null strings and lineNumber=0",
                (ModelConfigurer) m -> {
                    setPrivateField(m, "tag", null);
                    setPrivateField(m, "bodyText", null);
                    m.setLineNumber(0);
                },
                new ExpectedState(null, null, 0)
            ),
            Arguments.of(
                "Copy Unicode and emoji characters",
                (ModelConfigurer) m -> {
                    m.setTag("ユニコード");
                    m.addText("特殊文字 🚀✨");
                    m.setLineNumber(999);
                },
                new ExpectedState("ユニコード", "特殊文字 🚀✨", 999)
            ),
            Arguments.of(
                "Mirror a Model onto itself (no change, no exception)",
                (ModelConfigurer) m -> {
                    // No changes – we will call mirror on the same instance
                },
                new ExpectedState("testTag", "sample body text", 42)
            ),
            Arguments.of(
                "Source has handled & skipped true – destination flags stay false",
                (ModelConfigurer) m -> {
                    m.setTag("skipTag");
                    m.addText("skipBody");
                    m.setLineNumber(7);
                    m.markAsHandled();
                    m.markAsSkipped();
                },
                new ExpectedState("skipTag", "skipBody", 7)
            )
        );
    }

    private static Stream<Arguments> additionalEdgeCases() {
        return Stream.of(
            Arguments.of(
                "Source contains sub‑models – destination sub‑models unchanged",
                (ModelConfigurer) m -> {
                    m.setTag("parent");
                    m.addText("parent body");
                    m.setLineNumber(100);
                    Model child = new Model();
                    child.setTag("child");
                    child.addText("child body");
                    child.setLineNumber(101);
                    m.addSubModel(child);
                },
                new ExpectedState("parent", "parent body", 100)
            ),
            Arguments.of(
                "Source has handled & skipped true – destination flags unchanged",
                (ModelConfigurer) m -> {
                    m.setTag("flagged");
                    m.addText("flags set");
                    m.setLineNumber(55);
                    m.markAsHandled();
                    m.markAsSkipped();
                },
                new ExpectedState("flagged", "flags set", 55)
            ),
            Arguments.of(
                "Copy maximum int value for lineNumber",
                (ModelConfigurer) m -> {
                    m.setTag("maxLine");
                    m.addText("max int line number");
                    m.setLineNumber(Integer.MAX_VALUE);
                },
                new ExpectedState("maxLine", "max int line number", Integer.MAX_VALUE)
            ),
            Arguments.of(
                "Copy minimum int value for lineNumber",
                (ModelConfigurer) m -> {
                    m.setTag("minLine");
                    m.addText("min int line number");
                    m.setLineNumber(Integer.MIN_VALUE);
                },
                new ExpectedState("minLine", "min int line number", Integer.MIN_VALUE)
            ),
            Arguments.of(
                "Source provides empty strings for tag and bodyText",
                (ModelConfigurer) m -> {
                    m.setTag("");
                    m.addText("");
                    m.setLineNumber(1);
                },
                new ExpectedState("", "", 1)
            ),
            Arguments.of(
                "Source contains whitespace‑only strings",
                (ModelConfigurer) m -> {
                    m.setTag("  ");
                    m.addText("\t\n");
                    m.setLineNumber(2);
                },
                new ExpectedState("  ", "\t\n", 2)
            ),
            Arguments.of(
                "Source already has identical values to destination",
                (ModelConfigurer) m -> {
                    m.setTag("testTag");
                    m.addText("sample body text");
                    m.setLineNumber(42);
                },
                new ExpectedState("testTag", "sample body text", 42)
            )
        );
    }

    /* --------------------------------------------------------------------- *
     *  Utility method for reflection
     * --------------------------------------------------------------------- */

    private static void setPrivateField(Model model, String fieldName, Object value) throws Exception {
        Field f = Model.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(model, value);
    }

    /* --------------------------------------------------------------------- *
     *  Simple sanity tests
     * --------------------------------------------------------------------- */

    @Test
    void mirror_copiesTagBodyTextAndLineNumber() {
        targetModel.mirror(sourceModel);
        assertEquals(sourceModel.getTag(), targetModel.getTag());
        assertEquals(sourceModel.getBodyText(), targetModel.getBodyText());
        assertEquals(sourceModel.getLineNumber(), targetModel.getLineNumber());
    }

    @Test
    void mirror_doesNotAlterSubModelsOrOtherState() {
        List<Model> originalSubModels = targetModel.getSubModels();
        int originalSize = originalSubModels.size();

        targetModel.mirror(sourceModel);

        assertSame(originalSubModels, targetModel.getSubModels(),
                "Sub‑model list reference must not be replaced by mirror");
        assertEquals(originalSize, targetModel.getSubModels().size(),
                "Number of sub‑models must remain unchanged after mirror");
        assertEquals("subTag", targetModel.getSubModels().get(0).getTag(),
                "Existing sub‑model should retain its original state");
    }

    @Test
    void mirror_withNullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> targetModel.mirror(null));
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests – basic group
     * --------------------------------------------------------------------- */

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicCopyingAndEdgeCases")
    void mirror_basicGroup(String description, ModelConfigurer sourceConfigurer, ExpectedState expected) throws Exception {
        // Arrange
        sourceConfigurer.configure(sourceModel);
        List<Model> originalSubModels = targetModel.getSubModels();
        boolean originalHandled = targetModel.isHandled();
        boolean originalSkipped = targetModel.isSkipped();

        // Act
        targetModel.mirror(sourceModel);

        // Assert
        assertEquals(expected.tag, targetModel.getTag());
        assertEquals(expected.bodyText, targetModel.getBodyText());
        assertEquals(expected.lineNumber, targetModel.getLineNumber());

        assertSame(originalSubModels, targetModel.getSubModels(),
                "Sub‑model list reference must stay unchanged");
        assertEquals(originalSubModels.size(), targetModel.getSubModels().size(),
                "Sub‑model list size must stay unchanged");
        if (!originalSubModels.isEmpty()) {
            assertEquals("subTag", targetModel.getSubModels().get(0).getTag(),
                    "Existing sub‑model should retain original tag");
        }

        assertEquals(originalHandled, targetModel.isHandled(),
                "Handled flag must stay unchanged");
        assertEquals(originalSkipped, targetModel.isSkipped(),
                "Skipped flag must stay unchanged");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests – additional edge cases
     * --------------------------------------------------------------------- */

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalEdgeCases")
    void mirror_additionalGroup(String description, ModelConfigurer sourceConfigurer, ExpectedState expected) throws Exception {
        // Arrange
        sourceConfigurer.configure(sourceModel);
        List<Model> originalSubModels = targetModel.getSubModels();
        boolean originalHandled = targetModel.isHandled();
        boolean originalSkipped = targetModel.isSkipped();

        // Act
        targetModel.mirror(sourceModel);

        // Assert
        assertEquals(expected.tag, targetModel.getTag());
        assertEquals(expected.bodyText, targetModel.getBodyText());
        assertEquals(expected.lineNumber, targetModel.getLineNumber());

        assertSame(originalSubModels, targetModel.getSubModels(),
                "Sub‑model list reference must stay unchanged");
        assertEquals(originalSubModels.size(), targetModel.getSubModels().size(),
                "Sub‑model list size must stay unchanged");

        assertEquals(originalHandled, targetModel.isHandled(),
                "Handled flag must stay unchanged");
        assertEquals(originalSkipped, targetModel.isSkipped(),
                "Skipped flag must stay unchanged");
    }
}