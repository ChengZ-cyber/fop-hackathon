// Draws each shop item as a small ink-outlined SVG (64x64 box).
// The six seed items have their own drawing; anything an admin adds later
// falls back to a generic bowl (FOOD) or gift box (TOY). Display only.
// Gold parts use ochre, never the pencil yellow that means "action" in this UI.

window.itemSVG = function (item) {
  var INK = "#23262B", W = 'stroke="' + INK + '" stroke-width="3" stroke-linejoin="round" stroke-linecap="round"';
  var art = {
    "Dried Fish":
      '<path d="M6 32c9-12 25-15 37-5l11-9v28l-11-9C31 47 15 44 6 32z" fill="#E3B77A" ' + W + '/>' +
      '<path d="M26 24c4 5 4 11 0 16M33 25c3 4 3 10 0 14" fill="none" ' + W + '/>' +
      '<circle cx="15" cy="30" r="2.6" fill="' + INK + '"/>',
    "Energy Drink":
      '<path d="M19 12h26v44a4 4 0 01-4 4H23a4 4 0 01-4-4z" fill="#EE9C98" ' + W + '/>' +
      '<path d="M22 6h20l3 6H19z" fill="#D9D7D0" ' + W + '/>' +
      '<rect x="19" y="24" width="26" height="20" fill="#FFFFFF" ' + W + '/>' +
      '<path d="M34 27l-7 9h6l-3 7 8-10h-6z" fill="#D9902B" stroke="' + INK + '" stroke-width="2" stroke-linejoin="round"/>',
    "Star Candy":
      '<path d="M8 32l-5-7v14zM56 32l5-7v14z" fill="#EE9C98" ' + W + '/>' +
      '<path d="M32 9l6.5 13.5 14.5 2-10.5 10 2.5 14.5L32 42l-13 7 2.5-14.5-10.5-10 14.5-2z" fill="#D9902B" ' + W + '/>' +
      '<path d="M27 27l3 0M35 27l3 0" ' + W + '/>',
    "Yarn Ball":
      '<path d="M50 48c6 4 8 9 6 12" fill="none" ' + W + '/>' +
      '<circle cx="31" cy="33" r="21" fill="#EE9C98" ' + W + '/>' +
      '<path d="M14 25c11 3 25 1 34-9M11 37c14 3 29-1 39-14M20 51c5-11 16-19 31-21" fill="none" ' + W + '/>',
    "Magic Book":
      '<path d="M6 14c9-3 18-2 26 3v40c-8-5-17-6-26-3z" fill="#1F5E4A" ' + W + '/>' +
      '<path d="M58 14c-9-3-18-2-26 3v40c8-5 17-6 26-3z" fill="#2B7560" ' + W + '/>' +
      '<path d="M45 22l2.4 5 5.4.8-3.9 3.8.9 5.4-4.8-2.6-4.8 2.6.9-5.4-3.9-3.8 5.4-.8z" fill="#D9902B" stroke="' + INK + '" stroke-width="2" stroke-linejoin="round"/>',
    "Streak Charm":
      '<path d="M24 6c0 8 16 8 16 0" fill="none" ' + W + '/>' +
      '<circle cx="32" cy="36" r="20" fill="#D9902B" ' + W + '/>' +
      '<path d="M32 22c8 7 10 14 6 19-2 3-5 4-6 4s-4-1-6-4c-3-4-1-9 2-12 0 4 2 5 3 5-1-4 0-8 1-12z" fill="#FFFFFF" ' + W + '/>'
  };
  var body = art[item.name] || (item.type === "FOOD"
    ? '<path d="M8 30h48c0 14-10 24-24 24S8 44 8 30z" fill="#E3B77A" ' + W + '/><path d="M20 24c2-4 6-4 8 0M34 22c2-4 6-4 8 0" fill="none" ' + W + '/>'
    : '<rect x="10" y="26" width="44" height="28" fill="#EE9C98" ' + W + '/><rect x="7" y="18" width="50" height="10" fill="#D9902B" ' + W + '/><path d="M32 18v36M32 18c-6-10-14-8-12-2s12 2 12 2c6-10 14-8 12-2s-12 2-12 2" fill="none" ' + W + '/>');
  return '<svg viewBox="0 0 64 64" aria-hidden="true" xmlns="http://www.w3.org/2000/svg">' + body + "</svg>";
};
