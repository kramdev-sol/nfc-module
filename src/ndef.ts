// src/ndef.ts

/**
 * Utility functions to build NDEF (NFC Data Exchange Format) messages.
 * Specifically tailored for URI sharing via Host Card Emulation.
 */

/**
 * Encodes a standard string into a UTF-8 byte array.
 *
 * @param text The string to encode.
 * @returns Array of UTF-8 bytes.
 */
export function encodeStringToUtf8(text: string): number[] {
  const bytes: number[] = [];
  for (let i = 0; i < text.length; i++) {
    let charCode = text.charCodeAt(i);
    if (charCode < 0x80) {
      bytes.push(charCode);
    } else if (charCode < 0x800) {
      bytes.push(0xc0 | (charCode >> 6), 0x80 | (charCode & 0x3f));
    } else {
      bytes.push(
        0xe0 | (charCode >> 12),
        0x80 | ((charCode >> 6) & 0x3f),
        0x80 | (charCode & 0x3f)
      );
    }
  }
  return bytes;
}

/**
 * Constructs a raw NDEF Short Record containing a URI.
 * Follows the NFC Forum Type 4 Tag specification.
 *
 * @param uri The URI to encode (e.g., "https://example.com" or "solana:...")
 * @returns A byte array representing the complete NDEF record.
 * @throws Error if the URI is too long for a Short Record.
 */
export function buildNdefUriRecordBytes(uri: string): number[] {
  const utf8UriBytes = encodeStringToUtf8(uri);

  // 0x00 means no automatic URI prefix translation (like https://).
  // This ensures custom schemes like "solana:" are preserved exactly.
  const payload = [0x00, ...utf8UriBytes];

  if (payload.length > 255) {
    throw new Error('[NfcModule] URI exceeds the maximum length (254 bytes) for a Short Record NDEF message.');
  }

  // Constructing the NDEF message header and payload
  return [
    0xD1,           // MB=1 (Message Begin), ME=1 (Message End), SR=1 (Short Record), TNF=1 (Well-Known)
    0x01,           // Type Length (1 byte for 'U')
    payload.length, // Payload Length
    0x55,           // Type 'U' (URI)
    ...payload      // The actual URI payload
  ];
}