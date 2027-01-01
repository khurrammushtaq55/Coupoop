const DAY_MS = 24 * 60 * 60 * 1000;

// A streak counts consecutive calendar days with at least one sync moment.
// The timezone is fixed per pairing (taken from its first counted sync), so
// partners in different zones can't count the same day twice.
function nextStreak(prev, now, logOffsetMin) {
  const fallback = Number.isInteger(logOffsetMin) && Math.abs(logOffsetMin) <= 840 ? logOffsetMin : 0;
  const offset = prev?.tzOffsetMin ?? fallback;
  const dayOf = (d) => Math.floor((d.getTime() + offset * 60000) / DAY_MS);

  const today = dayOf(now);
  const lastDay = prev?.lastSyncDay ??
    (prev?.lastSyncMomentAt ? dayOf(prev.lastSyncMomentAt.toDate()) : null);

  if (prev && lastDay === today && prev.lastSyncDay != null) return null;

  let current = 1;
  if (lastDay === today) current = prev.currentStreak || 1; // legacy doc
  else if (lastDay === today - 1) current = (prev.currentStreak || 0) + 1;

  return {
    currentStreak: current,
    longestStreak: Math.max(prev?.longestStreak || 0, current),
    lastSyncDay: today,
    tzOffsetMin: offset
  };
}

module.exports = { nextStreak };
