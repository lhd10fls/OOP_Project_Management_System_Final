package app.service;

import app.io.CsvUtil;
import app.io.DataPaths;
import app.model.Staff;

import java.util.*;
import java.util.stream.Collectors;

public class StaffManager {
    private final List<Staff> staffList = new ArrayList<>();
    private static final String HEADER = "id,fullName,phone,position";

    public StaffManager() {
        CsvUtil.ensureFile(DataPaths.STAFF_CSV, HEADER);
        load();
    }

    public void load() {
        staffList.clear();
        for (String[] r : CsvUtil.readAll(DataPaths.STAFF_CSV)) {
            if (r.length < 4) continue;
            staffList.add(new Staff(r[0], r[1], r[2], r[3]));
        }
    }

    public void save() {
        List<String[]> rows = new ArrayList<>();
        for (Staff s : staffList) {
            rows.add(new String[]{s.getId(), s.getFullName(), s.getPhone(), s.getPosition()});
        }
        CsvUtil.writeAll(DataPaths.STAFF_CSV, HEADER, rows);
    }

    public List<Staff> getAll() {
        return Collections.unmodifiableList(staffList);
    }

    public boolean existsId(String id) {
        return staffList.stream().anyMatch(s -> s.getId().equalsIgnoreCase(id));
    }

    public void add(Staff s) {
        if (existsId(s.getId())) throw new IllegalArgumentException("ID nhân viên đã tồn tại!");
        staffList.add(s);
        save();
    }

    public void update(Staff s) {
        Staff old = findById(s.getId());
        if (old == null) throw new IllegalArgumentException("Không tìm thấy nhân viên!");
        old.setFullName(s.getFullName());
        old.setPhone(s.getPhone());
        old.setPosition(s.getPosition());
        save();
    }

    public void delete(String id) {
        staffList.removeIf(s -> s.getId().equalsIgnoreCase(id));
        save();
    }

    public Staff findById(String id) {
        return staffList.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public List<Staff> searchByName(String keyword) {
        String k = keyword.toLowerCase();
        return staffList.stream().filter(s -> s.getFullName().toLowerCase().contains(k)).collect(Collectors.toList());
    }
}
