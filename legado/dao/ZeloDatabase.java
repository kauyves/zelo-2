package com.dao;

@Database(
    entities = {
        BemEntity.class,
        TarefaEntity.class,
        ManutencaoEntity.class,
        PrestadorEntity.class
    },
    version = 1,
    exportSchema = true
)
public abstract class ZeloDatabase extends RoomDatabase {

    public abstract BemDao bemDao();

    public abstract TarefaDao tarefaDao();

    public abstract ManutencaoDao manutencaoDao();

    public abstract PrestadorDao prestadorDao();

    private static volatile ZeloDatabase INSTANCE;

    public static ZeloDatabase getDatabase(Context context) {

        if (INSTANCE == null) {
            synchronized (ZeloDatabase.class) {

                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        ZeloDatabase.class,
                        "zelo_database"
                    ).build();
                }
            }
        }

        return INSTANCE;
    }
}