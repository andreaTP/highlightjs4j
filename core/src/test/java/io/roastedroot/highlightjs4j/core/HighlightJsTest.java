package io.roastedroot.highlightjs4j.core;

import java.nio.charset.StandardCharsets;
import org.approvaltests.Approvals;
import org.approvaltests.core.Options;
import org.junit.jupiter.api.Test;

/*
To update the results in approvals run with:
`APPROVAL_TESTS_USE_REPORTER=AutoApproveReporter`
*/
public class HighlightJsTest {

    private static Options html() {
        return new Options().forFile().withExtension(".html");
    }

    private String readCode(String fixture) throws Exception {
        return new String(
                HighlightJsTest.class
                        .getResourceAsStream("/fixtures/" + fixture + "/code")
                        .readAllBytes(),
                StandardCharsets.UTF_8);
    }

    // Poor man Sanity check: this should fail if we are not hitting the cache
    // without cache highlight takes seconds on the first iteration
    private long MAX_EXEC_TIME_MS = 500;

    private String highlight(HighlightJs highlightJs, String code, String lang) {
        var before = System.nanoTime();
        var result = highlightJs.highlight(code, lang);
        var duration = (System.nanoTime() - before) / 1_000_000;

        System.out.println("elapsed: " + duration);
        // assertTrue(duration < MAX_EXEC_TIME_MS, "Highlighting took " + duration + " ms");
        return result;
    }

    @Test
    public void basicUsage() throws Exception {
        // Arrange
        var highlightJs = HighlightJs.builder().build();
        var code = readCode("js");

        // Act
        for (int i = 0; i < 10; i++) {
            highlight(highlightJs, code, "js");
        }
        var result = highlight(highlightJs, code, "javascript");

        // Assert
        Approvals.verify(result, html());
    }
}
