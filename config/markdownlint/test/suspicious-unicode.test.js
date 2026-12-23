const assert = require('node:assert/strict');
const test = require('node:test');

const rule = require('../rules/suspicious-unicode');

function lint(lines) {
  const errors = [];
  rule.function({ lines }, (error) => errors.push(error));
  return errors;
}

test('reports control, zero-width, and bidirectional characters with code points', () => {
  const errors = lint(['control\u0001', 'zero\u200Bwidth', 'bidi\u202Etext']);

  assert.deepEqual(errors.map(({ lineNumber, detail }) => [lineNumber, detail]), [
    [1, 'Suspicious character U+0001'],
    [2, 'Suspicious character U+200B'],
    [3, 'Suspicious character U+202E'],
  ]);
});

test('allows normal Unicode, tabs, and emoji joiner sequences', () => {
  assert.deepEqual(lint(['Résumé 日本語', 'tab\tseparated', '👩\u200D💻']), []);
});