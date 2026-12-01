# Keep Room database, entities, DAOs, and migrations intact
-keep class * extends androidx.room.RoomDatabase
-keep class com.danzyyy.moneytracker.data.local.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# Keep Android entrypoints & update broadcast receivers
-keep class com.danzyyy.moneytracker.MoneyTrackerApp { *; }
-keep class com.danzyyy.moneytracker.MainActivity { *; }
-keep class com.danzyyy.moneytracker.data.MoneyUpdateReplacedReceiver { *; }
-keep class com.danzyyy.moneytracker.data.MoneyInstallResultReceiver { *; }
-keep class com.danzyyy.moneytracker.data.BillReminderReceiver { *; }
-keep class com.danzyyy.moneytracker.domain.BackupPayload { *; }
