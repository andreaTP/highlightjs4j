import hljs from 'highlight.js';

export function highlight(code, lang, ignoreIllegals) {
    const result = hljs.highlight(code, {language: lang, ignoreIllegals: ignoreIllegals});
    return result.value;
}
