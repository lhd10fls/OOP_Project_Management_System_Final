package app.service;

import app.io.CsvUtil;
import app.io.DataPaths;
import app.model.Dish;
import app.model.enums.DishStatus;

import java.util.*;
import java.util.stream.Collectors;

public class DishManager {
    private final List<Dish> dishes = new ArrayList<>();
    private static final String HEADER = "id,name,category,price,status";

    public DishManager() {
        CsvUtil.ensureFile(DataPaths.DISH_CSV, HEADER);
        load();
    }

    public void load() {
        dishes.clear();
        for (String[] r : CsvUtil.readAll(DataPaths.DISH_CSV)) {
            if (r.length < 5) continue;
            dishes.add(new Dish(
                    r[0], r[1], r[2],
                    Double.parseDouble(r[3]),
                    DishStatus.valueOf(r[4])
            ));
        }
    }

    public void save() {
        List<String[]> rows = new ArrayList<>();
        for (Dish d : dishes) {
            rows.add(new String[]{
                    d.getId(), d.getName(), d.getCategory(),
                    String.valueOf(d.getPrice()), d.getStatus().name()
            });
        }
        CsvUtil.writeAll(DataPaths.DISH_CSV, HEADER, rows);
    }

    public List<Dish> getAll() { return Collections.unmodifiableList(dishes); }

    public boolean existsId(String id) {
        return dishes.stream().anyMatch(d -> d.getId().equalsIgnoreCase(id));
    }

    public void add(Dish d) {
        if (existsId(d.getId())) throw new IllegalArgumentException("ID món đã tồn tại!");
        dishes.add(d);
        save();
    }

    public void update(Dish d) {
        Dish old = findById(d.getId());
        if (old == null) throw new IllegalArgumentException("Không tìm thấy món!");
        old.setName(d.getName());
        old.setCategory(d.getCategory());
        old.setPrice(d.getPrice());
        old.setStatus(d.getStatus());
        save();
    }

    public void delete(String id) {
        dishes.removeIf(d -> d.getId().equalsIgnoreCase(id));
        save();
    }

    public Dish findById(String id) {
        return dishes.stream().filter(d -> d.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public List<Dish> searchByName(String keyword) {
        String k = keyword.toLowerCase();
        return dishes.stream().filter(d -> d.getName().toLowerCase().contains(k)).collect(Collectors.toList());
    }

    public List<Dish> filterByCategory(String cat) {
        String c = cat.toLowerCase();
        return dishes.stream().filter(d -> d.getCategory().toLowerCase().contains(c)).collect(Collectors.toList());
    }

    public List<Dish> filterByPrice(double min, double max) {
        return dishes.stream().filter(d -> d.getPrice() >= min && d.getPrice() <= max).collect(Collectors.toList());
    }

    public List<Dish> sortByNameAsc() {
        return dishes.stream().sorted(Comparator.comparing(Dish::getName)).collect(Collectors.toList());
    }

    public List<Dish> sortByPriceAsc() {
        return dishes.stream().sorted(Comparator.comparingDouble(Dish::getPrice)).collect(Collectors.toList());
    }
}
