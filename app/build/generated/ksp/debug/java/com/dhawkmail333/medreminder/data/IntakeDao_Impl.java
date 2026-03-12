package com.dhawkmail333.medreminder.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class IntakeDao_Impl implements IntakeDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<IntakeEntity> __insertionAdapterOfIntakeEntity;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfDeleteFutureForMedication;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatusStrict;

  private final SharedSQLiteStatement __preparedStmtOfMarkMissedBefore;

  public IntakeDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfIntakeEntity = new EntityInsertionAdapter<IntakeEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `intakes` (`id`,`medicationId`,`scheduledAt`,`status`,`takenAt`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final IntakeEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getMedicationId());
        statement.bindLong(3, entity.getScheduledAt());
        final String _tmp = __converters.fromIntakeStatus(entity.getStatus());
        statement.bindString(4, _tmp);
        if (entity.getTakenAt() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getTakenAt());
        }
      }
    };
    this.__preparedStmtOfDeleteFutureForMedication = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM intakes WHERE medicationId = ? AND scheduledAt >= ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE intakes SET status = ?, takenAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateStatusStrict = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE intakes\n"
                + "        SET status = ?, takenAt = ?\n"
                + "        WHERE id = ? AND medicationId = ? AND scheduledAt = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfMarkMissedBefore = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE intakes SET status = 'MISSED' WHERE status = 'PENDING' AND scheduledAt < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<IntakeEntity> entities,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfIntakeEntity.insert(entities);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFutureForMedication(final long medicationId, final long fromMs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteFutureForMedication.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, medicationId);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, fromMs);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteFutureForMedication.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatus(final long id, final IntakeStatus status, final Long takenAt,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromIntakeStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        if (takenAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, takenAt);
        }
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatusStrict(final long id, final long medicationId, final long scheduledAt,
      final IntakeStatus status, final Long takenAt,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatusStrict.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromIntakeStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        if (takenAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, takenAt);
        }
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, medicationId);
        _argIndex = 5;
        _stmt.bindLong(_argIndex, scheduledAt);
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateStatusStrict.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markMissedBefore(final long deadlineMs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkMissedBefore.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, deadlineMs);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfMarkMissedBefore.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<IntakeWithMedication>> observeByRange(final long fromMs, final long toMs) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            i.id AS intakeId,\n"
            + "            i.medicationId AS medicationId,\n"
            + "            m.name AS medicationName,\n"
            + "            m.dosage AS dosage,\n"
            + "            m.notes AS notes,\n"
            + "            i.scheduledAt AS scheduledAt,\n"
            + "            i.status AS status,\n"
            + "            i.takenAt AS takenAt\n"
            + "        FROM intakes i\n"
            + "        INNER JOIN medications m ON m.id = i.medicationId\n"
            + "        WHERE i.scheduledAt BETWEEN ? AND ?\n"
            + "        ORDER BY i.scheduledAt ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromMs);
    _argIndex = 2;
    _statement.bindLong(_argIndex, toMs);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"intakes",
        "medications"}, new Callable<List<IntakeWithMedication>>() {
      @Override
      @NonNull
      public List<IntakeWithMedication> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfIntakeId = 0;
          final int _cursorIndexOfMedicationId = 1;
          final int _cursorIndexOfMedicationName = 2;
          final int _cursorIndexOfDosage = 3;
          final int _cursorIndexOfNotes = 4;
          final int _cursorIndexOfScheduledAt = 5;
          final int _cursorIndexOfStatus = 6;
          final int _cursorIndexOfTakenAt = 7;
          final List<IntakeWithMedication> _result = new ArrayList<IntakeWithMedication>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final IntakeWithMedication _item;
            final long _tmpIntakeId;
            _tmpIntakeId = _cursor.getLong(_cursorIndexOfIntakeId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final String _tmpMedicationName;
            _tmpMedicationName = _cursor.getString(_cursorIndexOfMedicationName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpScheduledAt;
            _tmpScheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final Long _tmpTakenAt;
            if (_cursor.isNull(_cursorIndexOfTakenAt)) {
              _tmpTakenAt = null;
            } else {
              _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            }
            _item = new IntakeWithMedication(_tmpIntakeId,_tmpMedicationId,_tmpMedicationName,_tmpDosage,_tmpNotes,_tmpScheduledAt,_tmpStatus,_tmpTakenAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<IntakeWithMedication>> observeHistory(final int limit) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            i.id AS intakeId,\n"
            + "            i.medicationId AS medicationId,\n"
            + "            m.name AS medicationName,\n"
            + "            m.dosage AS dosage,\n"
            + "            m.notes AS notes,\n"
            + "            i.scheduledAt AS scheduledAt,\n"
            + "            i.status AS status,\n"
            + "            i.takenAt AS takenAt\n"
            + "        FROM intakes i\n"
            + "        INNER JOIN medications m ON m.id = i.medicationId\n"
            + "        WHERE i.status != 'PENDING'\n"
            + "        ORDER BY COALESCE(i.takenAt, i.scheduledAt) DESC\n"
            + "        LIMIT ?\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"intakes",
        "medications"}, new Callable<List<IntakeWithMedication>>() {
      @Override
      @NonNull
      public List<IntakeWithMedication> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfIntakeId = 0;
          final int _cursorIndexOfMedicationId = 1;
          final int _cursorIndexOfMedicationName = 2;
          final int _cursorIndexOfDosage = 3;
          final int _cursorIndexOfNotes = 4;
          final int _cursorIndexOfScheduledAt = 5;
          final int _cursorIndexOfStatus = 6;
          final int _cursorIndexOfTakenAt = 7;
          final List<IntakeWithMedication> _result = new ArrayList<IntakeWithMedication>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final IntakeWithMedication _item;
            final long _tmpIntakeId;
            _tmpIntakeId = _cursor.getLong(_cursorIndexOfIntakeId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final String _tmpMedicationName;
            _tmpMedicationName = _cursor.getString(_cursorIndexOfMedicationName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpScheduledAt;
            _tmpScheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final Long _tmpTakenAt;
            if (_cursor.isNull(_cursorIndexOfTakenAt)) {
              _tmpTakenAt = null;
            } else {
              _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            }
            _item = new IntakeWithMedication(_tmpIntakeId,_tmpMedicationId,_tmpMedicationName,_tmpDosage,_tmpNotes,_tmpScheduledAt,_tmpStatus,_tmpTakenAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getPendingForReminders(final long fromMs, final long toMs,
      final Continuation<? super List<ReminderPayload>> $completion) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            i.id AS intakeId,\n"
            + "            m.name AS medicationName,\n"
            + "            m.dosage AS dosage,\n"
            + "            i.scheduledAt AS scheduledAt,\n"
            + "            i.status AS status\n"
            + "        FROM intakes i\n"
            + "        INNER JOIN medications m ON m.id = i.medicationId\n"
            + "        WHERE i.status = 'PENDING'\n"
            + "          AND i.scheduledAt BETWEEN ? AND ?\n"
            + "        ORDER BY i.scheduledAt ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromMs);
    _argIndex = 2;
    _statement.bindLong(_argIndex, toMs);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReminderPayload>>() {
      @Override
      @NonNull
      public List<ReminderPayload> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfIntakeId = 0;
          final int _cursorIndexOfMedicationName = 1;
          final int _cursorIndexOfDosage = 2;
          final int _cursorIndexOfScheduledAt = 3;
          final int _cursorIndexOfStatus = 4;
          final List<ReminderPayload> _result = new ArrayList<ReminderPayload>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderPayload _item;
            final long _tmpIntakeId;
            _tmpIntakeId = _cursor.getLong(_cursorIndexOfIntakeId);
            final String _tmpMedicationName;
            _tmpMedicationName = _cursor.getString(_cursorIndexOfMedicationName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final long _tmpScheduledAt;
            _tmpScheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            _item = new ReminderPayload(_tmpIntakeId,_tmpMedicationName,_tmpDosage,_tmpScheduledAt,_tmpStatus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getReminderPayload(final long intakeId,
      final Continuation<? super ReminderPayload> $completion) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            i.id AS intakeId,\n"
            + "            m.name AS medicationName,\n"
            + "            m.dosage AS dosage,\n"
            + "            i.scheduledAt AS scheduledAt,\n"
            + "            i.status AS status\n"
            + "        FROM intakes i\n"
            + "        INNER JOIN medications m ON m.id = i.medicationId\n"
            + "        WHERE i.id = ?\n"
            + "        LIMIT 1\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, intakeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ReminderPayload>() {
      @Override
      @Nullable
      public ReminderPayload call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfIntakeId = 0;
          final int _cursorIndexOfMedicationName = 1;
          final int _cursorIndexOfDosage = 2;
          final int _cursorIndexOfScheduledAt = 3;
          final int _cursorIndexOfStatus = 4;
          final ReminderPayload _result;
          if (_cursor.moveToFirst()) {
            final long _tmpIntakeId;
            _tmpIntakeId = _cursor.getLong(_cursorIndexOfIntakeId);
            final String _tmpMedicationName;
            _tmpMedicationName = _cursor.getString(_cursorIndexOfMedicationName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final long _tmpScheduledAt;
            _tmpScheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            _result = new ReminderPayload(_tmpIntakeId,_tmpMedicationName,_tmpDosage,_tmpScheduledAt,_tmpStatus);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
