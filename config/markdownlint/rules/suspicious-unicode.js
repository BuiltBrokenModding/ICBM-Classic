const suspiciousRanges = [
  [0x00ad, 0x00ad],
  [0x034f, 0x034f],
  [0x061c, 0x061c],
  [0x180e, 0x180e],
  [0x200b, 0x200b],
  [0x200e, 0x200f],
  [0x202a, 0x202e],
  [0x2060, 0x206f],
  [0xfeff, 0xfeff],
];

function isSuspiciousCodePoint(codePoint) {
  const isControl = (codePoint <= 0x1f && codePoint !== 0x09) || (codePoint >= 0x7f && codePoint <= 0x9f);
  return isControl || suspiciousRanges.some(([start, end]) => codePoint >= start && codePoint <= end);
}

module.exports = {
  names: ['suspicious-unicode'],
  description: 'Disallow suspicious control and invisible Unicode characters',
  tags: ['security'],
  function: function (params, onError) {
    params.lines.forEach((line, index) => {
      for (const character of line) {
        const codePoint = character.codePointAt(0);
        if (isSuspiciousCodePoint(codePoint)) {
          const hexCodePoint = codePoint.toString(16).toUpperCase().padStart(4, '0');
          onError({
            lineNumber: index + 1,
            detail: `Suspicious character U+${hexCodePoint}`,
          });
        }
      }
    });
  },
};