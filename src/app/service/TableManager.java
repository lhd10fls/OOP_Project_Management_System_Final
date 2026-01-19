package app.service;

import app.io.CsvUtil;
import app.io.DataPaths;
import app.model.TableEntity;
import app.model.enums.TableStatus;

import java.util.*;
import java.util.stream.Collectors;

public class TableManager {
    private final List<TableEntity> tables = new ArrayList<>();
    private static final String HEADER = "id,seats,status";

    public TableManager() {
        CsvUtil.ensureFile(DataPaths.TABLE_CSV, HEADER);
        load();
    }

    public void load() {
        tables.clear();
        for (String[] r : CsvUtil.readAll(DataPaths.TABLE_CSV)) {
            if (r.length < 3) continue;
            tables.add(new TableEntity(r[0], Integer.parseInt(r[1]), TableStatus.valueOf(r[2])));
        }
    }

    public void save() {
        List<String[]> rows = new ArrayList<>();
        for (TableEntity t : tables) {
            rows.add(new String[]{t.getId(), String.valueOf(t.getSeats()), t.getStatus().name()});
        }
        CsvUtil.writeAll(DataPaths.TABLE_CSV, HEADER, rows);
    }

    public List<TableEntity> getAll() {
        return Collections.unmodifiableList(tables);
    }

    public boolean existsId(String id) {
        return tables.stream().anyMatch(t -> t.getId().equalsIgnoreCase(id));
    }

    public void add(TableEntity t) {
        if (existsId(t.getId())) throw new IllegalArgumentException("ID bàn đã tồn tại!");
        tables.add(t);
        save();
    }

    public void delete(String id) {
        tables.removeIf(t -> t.getId().equalsIgnoreCase(id));
        save();
    }

    public TableEntity findById(String id) {
        return tables.stream().filter(t -> t.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public void setStatus(String tableId, TableStatus st) {
        TableEntity t = findById(tableId);
        if (t == null) throw new IllegalArgumentException("Không tìm thấy bàn!");
        t.setStatus(st);
        save();
    }

    public List<TableEntity> filterByStatus(TableStatus st) {
        return tables.stream().filter(t -> t.getStatus() == st).collect(Collectors.toList());
    }

    public boolean exists(String tableId) {
        return tables.stream()
                .anyMatch(t -> t.getId().equalsIgnoreCase(tableId));
    }

    public boolean isAvailable(String tableId) {
        return tables.stream()
                .filter(t -> t.getId().equalsIgnoreCase(tableId))
                .anyMatch(t -> t.getStatus() == TableStatus.EMPTY);
    }

    public void setOccupied(String tableId) {
        tables.stream()
                .filter(t -> t.getId().equalsIgnoreCase(tableId))
                .findFirst()
                .ifPresent(t -> t.setStatus(TableStatus.RESERVED));
        save();
    }
}
