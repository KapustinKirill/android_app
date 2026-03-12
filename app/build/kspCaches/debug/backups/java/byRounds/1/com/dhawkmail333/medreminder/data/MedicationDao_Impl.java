package com.dhawkmail333.medreminder.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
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
public final class MedicationDao_Impl implements MedicationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MedicationEntity> __insertionAdapterOfMedicationEntity;

  private final EntityDeletionOrUpdateAdapter<MedicationEntity> __updateAdapterOfMedicationEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public MedicationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMedicationEntity = new EntityInsertionAdapter<MedicationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `medications` (`id`,`name`,`dosage`,`notes`,`startEpochDay`,`endEpochDay`,`weekDaysMask`,`timesCsv`,`isActive`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MedicationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDosage());
        statement.bindString(4, entity.getNotes());
        statement.bindLong(5, entity.getStartEpochDay());
        if (entity.getEndEpochDay() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getEndEpochDay());
        }
        statement.bindLong(7, entity.getWeekDaysMask());
        statement.bindString(8, entity.getTimesCsv());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(9, _tmp);
        statement.bindLong(10, entity.getCreatedAt());
      }
    };
    this.__updateAdapterOfMedicationEntity = new EntityDeletionOrUpdateAdapter<MedicationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `medications` SET `id` = ?,`name` = ?,`dosage` = ?,`notes` = ?,`startEpochDay` = ?,`endEpochDay` = ?,`weekDaysMask` = ?,`timesCsv` = ?,`isActive` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MedicationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDosage());
        statement.bindString(4, entity.getNotes());
        statement.bindLong(5, entity.getStartEpochDay());
        if (entity.getEndEpochDay() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getEndEpochDay());
        }
        statement.bindLong(7, entity.getWeekDaysMask());
        statement.bindString(8, entity.getTimesCsv());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(9, _tmp);
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindLong(11, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM medications WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final MedicationEntity entity,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMedicationEntity.insertAndReturnId(entity);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final MedicationEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMedicationEntity.handle(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MedicationEntity>> observeAll() {
    final String _sql = "SELECT * FROM medications ORDER BY name COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"medications"}, new Callable<List<MedicationEntity>>() {
      @Override
      @NonNull
      public List<MedicationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfStartEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "startEpochDay");
          final int _cursorIndexOfEndEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "endEpochDay");
          final int _cursorIndexOfWeekDaysMask = CursorUtil.getColumnIndexOrThrow(_cursor, "weekDaysMask");
          final int _cursorIndexOfTimesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "timesCsv");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<MedicationEntity> _result = new ArrayList<MedicationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MedicationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpStartEpochDay;
            _tmpStartEpochDay = _cursor.getLong(_cursorIndexOfStartEpochDay);
            final Long _tmpEndEpochDay;
            if (_cursor.isNull(_cursorIndexOfEndEpochDay)) {
              _tmpEndEpochDay = null;
            } else {
              _tmpEndEpochDay = _cursor.getLong(_cursorIndexOfEndEpochDay);
            }
            final int _tmpWeekDaysMask;
            _tmpWeekDaysMask = _cursor.getInt(_cursorIndexOfWeekDaysMask);
            final String _tmpTimesCsv;
            _tmpTimesCsv = _cursor.getString(_cursorIndexOfTimesCsv);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new MedicationEntity(_tmpId,_tmpName,_tmpDosage,_tmpNotes,_tmpStartEpochDay,_tmpEndEpochDay,_tmpWeekDaysMask,_tmpTimesCsv,_tmpIsActive,_tmpCreatedAt);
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
  public Object getAllActive(final Continuation<? super List<MedicationEntity>> $completion) {
    final String _sql = "SELECT * FROM medications WHERE isActive = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MedicationEntity>>() {
      @Override
      @NonNull
      public List<MedicationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfStartEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "startEpochDay");
          final int _cursorIndexOfEndEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "endEpochDay");
          final int _cursorIndexOfWeekDaysMask = CursorUtil.getColumnIndexOrThrow(_cursor, "weekDaysMask");
          final int _cursorIndexOfTimesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "timesCsv");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<MedicationEntity> _result = new ArrayList<MedicationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MedicationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpStartEpochDay;
            _tmpStartEpochDay = _cursor.getLong(_cursorIndexOfStartEpochDay);
            final Long _tmpEndEpochDay;
            if (_cursor.isNull(_cursorIndexOfEndEpochDay)) {
              _tmpEndEpochDay = null;
            } else {
              _tmpEndEpochDay = _cursor.getLong(_cursorIndexOfEndEpochDay);
            }
            final int _tmpWeekDaysMask;
            _tmpWeekDaysMask = _cursor.getInt(_cursorIndexOfWeekDaysMask);
            final String _tmpTimesCsv;
            _tmpTimesCsv = _cursor.getString(_cursorIndexOfTimesCsv);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new MedicationEntity(_tmpId,_tmpName,_tmpDosage,_tmpNotes,_tmpStartEpochDay,_tmpEndEpochDay,_tmpWeekDaysMask,_tmpTimesCsv,_tmpIsActive,_tmpCreatedAt);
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
  public Object getById(final long id, final Continuation<? super MedicationEntity> $completion) {
    final String _sql = "SELECT * FROM medications WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MedicationEntity>() {
      @Override
      @Nullable
      public MedicationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfStartEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "startEpochDay");
          final int _cursorIndexOfEndEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "endEpochDay");
          final int _cursorIndexOfWeekDaysMask = CursorUtil.getColumnIndexOrThrow(_cursor, "weekDaysMask");
          final int _cursorIndexOfTimesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "timesCsv");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final MedicationEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpStartEpochDay;
            _tmpStartEpochDay = _cursor.getLong(_cursorIndexOfStartEpochDay);
            final Long _tmpEndEpochDay;
            if (_cursor.isNull(_cursorIndexOfEndEpochDay)) {
              _tmpEndEpochDay = null;
            } else {
              _tmpEndEpochDay = _cursor.getLong(_cursorIndexOfEndEpochDay);
            }
            final int _tmpWeekDaysMask;
            _tmpWeekDaysMask = _cursor.getInt(_cursorIndexOfWeekDaysMask);
            final String _tmpTimesCsv;
            _tmpTimesCsv = _cursor.getString(_cursorIndexOfTimesCsv);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new MedicationEntity(_tmpId,_tmpName,_tmpDosage,_tmpNotes,_tmpStartEpochDay,_tmpEndEpochDay,_tmpWeekDaysMask,_tmpTimesCsv,_tmpIsActive,_tmpCreatedAt);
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
