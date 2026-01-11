package app.io;

import java.nio.file.Path;

public final class DataPaths {
    private DataPaths() {}

    public static final Path DATA_DIR = Path.of("data");
    public static final Path DISH_CSV = DATA_DIR.resolve("monan.csv");
    public static final Path TABLE_CSV = DATA_DIR.resolve("ban.csv");
    public static final Path STAFF_CSV = DATA_DIR.resolve("nhanvien.csv");
    public static final Path INVOICE_CSV = DATA_DIR.resolve("hoadon.csv");
    public static final Path USERS_CSV = DATA_DIR.resolve("users.csv");
}
