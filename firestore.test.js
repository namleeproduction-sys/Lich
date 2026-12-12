const { describe, it, before, after, beforeEach } = require('node:test');
const { readFileSync } = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0127372189';
const DATABASE_ID = 'ai-studio-android-lchvnnin-8e1ee239-2c0f-4265-ad7f-bfd5493d38e6';

let testEnv;

function validNotePayload(userId, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId,
    title: 'Họp tổng kết dự án',
    content: 'Chuẩn bị báo cáo tiến độ quý này và tài liệu trình bày.',
    dateKey: '2026-05-15',
    category: 'TASK',
    priority: 'HIGH',
    completed: false,
    reminderEnabled: true,
    reminderHour: 9,
    reminderMinute: 30,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

describe('Firestore Security Rules - Lịch Vạn Niên Notes & Reminders', () => {
  before(async () => {
    const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host,
        port: Number(portStr),
        rules: readFileSync('firestore.rules', 'utf8'),
      },
    });
  });

  after(async () => {
    if (testEnv) {
      await testEnv.cleanup();
    }
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  it('denies unauthenticated users from reading or writing any note', async () => {
    const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    const colRef = unauthDb.collection('users').doc('alice').collection('calendarNotes');
    const docRef = colRef.doc('note-1');

    await assertFails(colRef.get());
    await assertFails(docRef.get());
    await assertFails(docRef.set(validNotePayload('alice')));
  });

  it('allows owner to create, list, get, update, toggle completion, and delete notes', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const colRef = aliceDb.collection('users').doc('alice').collection('calendarNotes');
    const docRef = colRef.doc('note_01');

    await assertSucceeds(docRef.set(validNotePayload('alice')));
    await assertSucceeds(colRef.orderBy('dateKey').get());
    await assertSucceeds(docRef.get());

    // Partial update: toggle completion (mirrors Kotlin toggleCompleted)
    await assertSucceeds(
      docRef.update({
        completed: true,
        updatedAt: new Date(Date.now() - 500),
      }),
    );

    // Full content update (mirrors Kotlin updateNote)
    await assertSucceeds(
      docRef.update({
        title: 'Cập nhật lịch họp chiều',
        content: 'Chuyển sang phòng họp B2.',
        dateKey: '2026-05-16',
        category: 'EVENT',
        priority: 'NORMAL',
        completed: false,
        reminderEnabled: true,
        reminderHour: 14,
        reminderMinute: 15,
        updatedAt: new Date(Date.now() - 200),
      }),
    );

    await assertSucceeds(docRef.delete());
  });

  it('denies another authenticated user from reading, creating, updating, or deleting Alice notes', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const bobDb = testEnv.authenticatedContext('bob').firestore(DATABASE_ID);

    const aliceDoc = aliceDb.collection('users').doc('alice').collection('calendarNotes').doc('note-private');
    await assertSucceeds(aliceDoc.set(validNotePayload('alice')));

    const bobViewingAliceCol = bobDb.collection('users').doc('alice').collection('calendarNotes');
    const bobViewingAliceDoc = bobViewingAliceCol.doc('note-private');

    await assertFails(bobViewingAliceCol.get());
    await assertFails(bobViewingAliceDoc.get());
    await assertFails(bobViewingAliceCol.doc('note-spoof').set(validNotePayload('bob')));
    await assertFails(bobViewingAliceCol.doc('note-spoof-2').set(validNotePayload('alice')));
    await assertFails(bobViewingAliceDoc.update({ completed: true, updatedAt: new Date() }));
    await assertFails(bobViewingAliceDoc.delete());
  });

  it('rejects malformed payloads, extra fields, invalid enums, out-of-range times, and immutable field tampering', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const colRef = aliceDb.collection('users').doc('alice').collection('calendarNotes');

    // Empty title
    await assertFails(colRef.doc('bad-title').set(validNotePayload('alice', { title: '' })));
    // Invalid dateKey format
    await assertFails(colRef.doc('bad-date').set(validNotePayload('alice', { dateKey: '15-05-2026' })));
    // Invalid category
    await assertFails(colRef.doc('bad-cat').set(validNotePayload('alice', { category: 'SECRET' })));
    // Invalid priority
    await assertFails(colRef.doc('bad-prio').set(validNotePayload('alice', { priority: 'URGENT' })));
    // Out-of-range hour / minute
    await assertFails(colRef.doc('bad-hour').set(validNotePayload('alice', { reminderHour: 24 })));
    await assertFails(colRef.doc('bad-min').set(validNotePayload('alice', { reminderMinute: 60 })));
    // Undeclared extra field (mass assignment)
    await assertFails(colRef.doc('extra-field').set(validNotePayload('alice', { role: 'admin' })));
    // Spoofed userId inside own subcollection
    await assertFails(colRef.doc('spoof-uid').set(validNotePayload('bob')));

    // Create valid note, then verify immutable fields cannot be modified
    const goodDoc = colRef.doc('good-note');
    await assertSucceeds(goodDoc.set(validNotePayload('alice')));
    await assertFails(goodDoc.update({ userId: 'bob', updatedAt: new Date() }));
    await assertFails(goodDoc.update({ createdAt: new Date(Date.now() - 60000), updatedAt: new Date() }));
  });

  it('denies access to arbitrary undeclared collections', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    await assertFails(aliceDb.collection('publicNotes').doc('x').set({ hello: 'world' }));
    await assertFails(aliceDb.collection('users').doc('alice').get());
  });
});
