// Lightweight, zero-dependency QR Code SVG generator (Byte mode, ECC-L, Versions 1-10)
const EXP = new Uint8Array(512);
const LOG = new Uint8Array(256);
(() => {
  let x = 1;
  for (let i = 0; i < 255; i++) {
    EXP[i] = x;
    LOG[x] = i;
    x <<= 1;
    if (x & 0x100) x ^= 0x11d;
  }
  for (let i = 255; i < 512; i++) EXP[i] = EXP[i - 255];
})();

function gfMul(a, b) {
  return (a === 0 || b === 0) ? 0 : EXP[LOG[a] + LOG[b]];
}

function rsGeneratorPoly(deg) {
  let poly = [1];
  for (let i = 0; i < deg; i++) {
    const next = new Array(poly.length + 1).fill(0);
    const factor = EXP[i];
    for (let j = 0; j < poly.length; j++) {
      next[j] ^= poly[j];
      next[j + 1] ^= gfMul(poly[j], factor);
    }
    poly = next;
  }
  return poly;
}

function rsEncode(data, ecCount) {
  const gen = rsGeneratorPoly(ecCount);
  const res = new Array(data.length + ecCount).fill(0);
  for (let i = 0; i < data.length; i++) res[i] = data[i];
  for (let i = 0; i < data.length; i++) {
    const coef = res[i];
    if (coef !== 0) {
      for (let j = 0; j < gen.length; j++) {
        res[i + j] ^= gfMul(gen[j], coef);
      }
    }
  }
  return res.slice(data.length);
}

// [version, totalCodewords, ecPerBlock, blocksG1, dataPerBlockG1, blocksG2, dataPerBlockG2]
const VERSIONS = [
  null,
  [1, 26, 7, 1, 19, 0, 0],
  [2, 44, 10, 1, 34, 0, 0],
  [3, 70, 15, 1, 55, 0, 0],
  [4, 100, 20, 1, 80, 0, 0],
  [5, 134, 26, 1, 108, 0, 0],
  [6, 172, 18, 2, 68, 0, 0],
  [7, 196, 20, 2, 78, 0, 0],
  [8, 242, 24, 2, 97, 0, 0],
  [9, 292, 30, 2, 116, 0, 0],
  [10, 346, 18, 2, 68, 2, 69]
];

const ALIGN_POS = [
  [], [], [6, 18], [6, 22], [6, 26], [6, 30], [6, 34],
  [6, 22, 38], [6, 24, 42], [6, 26, 46], [6, 28, 50]
];

function encodeData(text) {
  const bytes = new TextEncoder().encode(text);
  let ver = 1;
  while (ver < VERSIONS.length) {
    const [, , , b1, d1, b2, d2] = VERSIONS[ver];
    const cap = b1 * d1 + b2 * d2;
    const headerBits = ver >= 10 ? 20 : 12;
    if (bytes.length * 8 + headerBits <= cap * 8) break;
    ver++;
  }
  if (ver >= VERSIONS.length) ver = VERSIONS.length - 1;

  const [, , ecPerBlock, b1, d1, b2, d2] = VERSIONS[ver];
  const totalData = b1 * d1 + b2 * d2;

  const bits = [];
  const pushBits = (val, len) => {
    for (let i = len - 1; i >= 0; i--) bits.push((val >> i) & 1);
  };

  pushBits(0b0100, 4); // Byte mode
  pushBits(bytes.length, ver >= 10 ? 16 : 8);
  for (const b of bytes) pushBits(b, 8);

  const maxBits = totalData * 8;
  for (let i = 0; i < 4 && bits.length < maxBits; i++) bits.push(0);
  while (bits.length % 8 !== 0) bits.push(0);

  const padBytes = [0xec, 0x11];
  let p = 0;
  while (bits.length < maxBits) {
    pushBits(padBytes[p % 2], 8);
    p++;
  }

  const dataBytes = [];
  for (let i = 0; i < bits.length; i += 8) {
    let val = 0;
    for (let j = 0; j < 8; j++) val = (val << 1) | bits[i + j];
    dataBytes.push(val);
  }

  const blocks = [];
  const ecBlocks = [];
  let offset = 0;
  for (let i = 0; i < b1; i++) {
    const slice = dataBytes.slice(offset, offset + d1);
    blocks.push(slice);
    ecBlocks.push(rsEncode(slice, ecPerBlock));
    offset += d1;
  }
  for (let i = 0; i < b2; i++) {
    const slice = dataBytes.slice(offset, offset + d2);
    blocks.push(slice);
    ecBlocks.push(rsEncode(slice, ecPerBlock));
    offset += d2;
  }

  const interleaved = [];
  const maxD = Math.max(d1, d2);
  for (let i = 0; i < maxD; i++) {
    for (const blk of blocks) if (i < blk.length) interleaved.push(blk[i]);
  }
  for (let i = 0; i < ecPerBlock; i++) {
    for (const ec of ecBlocks) interleaved.push(ec[i]);
  }

  return { ver, codewords: interleaved };
}

function buildMatrix(ver, codewords) {
  const size = ver * 4 + 17;
  const mat = Array.from({ length: size }, () => new Int8Array(size).fill(-1));
  const reserved = Array.from({ length: size }, () => new Uint8Array(size));

  const setModule = (r, c, val, res = true) => {
    if (r < 0 || c < 0 || r >= size || c >= size) return;
    mat[r][c] = val ? 1 : 0;
    if (res) reserved[r][c] = 1;
  };

  const drawFinder = (r0, c0) => {
    for (let r = -1; r <= 7; r++) {
      for (let c = -1; c <= 7; c++) {
        const inBox = r >= 0 && r <= 6 && c >= 0 && c <= 6;
        const dark = inBox && (
          r === 0 || r === 6 || c === 0 || c === 6 ||
          (r >= 2 && r <= 4 && c >= 2 && c <= 4)
        );
        setModule(r0 + r, c0 + c, dark);
      }
    }
  };

  drawFinder(0, 0);
  drawFinder(0, size - 7);
  drawFinder(size - 7, 0);

  // Timing patterns
  for (let i = 8; i < size - 8; i++) {
    setModule(6, i, i % 2 === 0);
    setModule(i, 6, i % 2 === 0);
  }

  // Alignment patterns
  const pos = ALIGN_POS[ver];
  for (const r of pos) {
    for (const c of pos) {
      if (reserved[r][c]) continue;
      for (let dr = -2; dr <= 2; dr++) {
        for (let dc = -2; dc <= 2; dc++) {
          const dark = Math.abs(dr) === 2 || Math.abs(dc) === 2 || (dr === 0 && dc === 0);
          setModule(r + dr, c + dc, dark);
        }
      }
    }
  }

  // Reserve format info + dark module
  for (let i = 0; i < 9; i++) {
    if (!reserved[8][i]) reserved[8][i] = 1;
    if (!reserved[i][8]) reserved[i][8] = 1;
  }
  for (let i = 0; i < 8; i++) {
    reserved[8][size - 1 - i] = 1;
    reserved[size - 1 - i][8] = 1;
  }
  setModule(size - 8, 8, 1);

  // Reserve version info for ver >= 7
  if (ver >= 7) {
    for (let i = 0; i < 6; i++) {
      for (let j = 0; j < 3; j++) {
        reserved[i][size - 11 + j] = 1;
        reserved[size - 11 + j][i] = 1;
      }
    }
  }

  // Place data bits
  const bits = [];
  for (const b of codewords) {
    for (let i = 7; i >= 0; i--) bits.push((b >> i) & 1);
  }

  let bitIdx = 0;
  let up = true;
  for (let col = size - 1; col >= 1; col -= 2) {
    if (col === 6) col--;
    for (let step = 0; step < size; step++) {
      const r = up ? size - 1 - step : step;
      for (let dc = 0; dc < 2; dc++) {
        const c = col - dc;
        if (!reserved[r][c]) {
          const bit = bitIdx < bits.length ? bits[bitIdx++] : 0;
          const masked = ((r + c) % 2 === 0) ? (bit ^ 1) : bit; // Mask 0
          mat[r][c] = masked;
        }
      }
    }
    up = !up;
  }

  // Format info for ECC-L (01), Mask 0 (000) -> 01000 -> BCH + XOR 101010000010010 = 0x77C4 (111011111000100)
  const fmt = 0b111011111000100;
  for (let i = 0; i <= 5; i++) setModule(8, i, (fmt >> (14 - i)) & 1, false);
  setModule(8, 7, (fmt >> 8) & 1, false);
  setModule(8, 8, (fmt >> 7) & 1, false);
  setModule(7, 8, (fmt >> 6) & 1, false);
  for (let i = 9; i <= 14; i++) setModule(14 - i, 8, (fmt >> (14 - i)) & 1, false);

  for (let i = 0; i < 8; i++) setModule(size - 1 - i, 8, (fmt >> (14 - i)) & 1, false);
  for (let i = 7; i >= 0; i--) setModule(8, size - 1 - i, (fmt >> i) & 1, false);

  return mat;
}

export function generateQrSvg(text, pxSize = 210) {
  const { ver, codewords } = encodeData(text);
  const mat = buildMatrix(ver, codewords);
  const n = mat.length;
  const quiet = 2;
  const total = n + quiet * 2;

  let paths = '';
  for (let r = 0; r < n; r++) {
    for (let c = 0; c < n; c++) {
      if (mat[r][c] === 1) {
        paths += `M${c + quiet},${r + quiet}h1v1h-1z`;
      }
    }
  }

  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${total} ${total}" width="${pxSize}" height="${pxSize}" shape-rendering="crispEdges" role="img" aria-label="UPI Payment QR Code">
    <rect width="${total}" height="${total}" fill="#ffffff"/>
    <path d="${paths}" fill="#0a0a0b"/>
  </svg>`;
}
