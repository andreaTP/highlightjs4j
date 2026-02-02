package io.roastedroot.highlightjs4j.core;

import static java.nio.charset.StandardCharsets.UTF_8;

import io.roastedroot.quickjs4j.annotations.GuestFunction;
import io.roastedroot.quickjs4j.annotations.Invokables;
import io.roastedroot.quickjs4j.core.Engine;
import io.roastedroot.quickjs4j.core.Runner;
import java.io.IOException;
import java.io.UncheckedIOException;

public final class HighlightJs implements AutoCloseable {
    private final Runner runner;
    private final JsApi api;

    @Invokables("from_js")
    interface JsApi {
        @GuestFunction
        String highlight(String code, String language, boolean ignoreIllegals);
    }

    private HighlightJs() {
        var engine = Engine.builder().addInvokables(JsApi_Invokables.toInvokables()).build();
        runner = Runner.builder().withEngine(engine).build();
        try {
            var jsLibrary =
                    new String(
                            HighlightJs.class
                                    .getResourceAsStream("/highlight.js/dist/out.js")
                                    .readAllBytes(),
                            UTF_8);
            api = JsApi_Invokables.create(jsLibrary, runner);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load js library code from classpath", e);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public String highlight(String code, String lang) {
        return api.highlight(code, lang, true);
    }

    @Override
    public void close() {
        if (runner != null) {
            runner.close();
        }
    }

    public static final class Builder {
        private Builder() {}

        public HighlightJs build() {
            return new HighlightJs();
        }
    }
}
